package com.deskmedia.config.mybatis;

import cn.hutool.core.util.ClassUtil;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.toolkit.PluginUtils;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.StringUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExistsExpression;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.parser.CCJSqlParserManager;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.select.*;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.sql.Connection;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 租户数据隔离拦截器
 *
 * @author chenjc
 * @date 2023/11/20 15:37
 */
@Slf4j
@Component
@Intercepts({@Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})})
public class TenantIsolateInterceptor implements Interceptor {


    /**
     * 实体类所在包
     */
    private static final String SCAN_ENTITY_PACKAGE = "com.deskmedia.business";

    /**
     * 租户实体类基类
     */
    private static final Class<BaseTenantEntity> SCAN_ENTITY_BASE_CLASS = BaseTenantEntity.class;

    /**
     * 需要过滤的表名，在这个bean被初始化时赋值
     *
     * @see #postConstruct
     */
    private static final Set<String> tenantTableNameSet = new HashSet<>();

    /**
     * 不需要添加租户条件的方法名
     */
    private static final List<String> ignoreMethodNameSet = Arrays.asList("selectById", "selectBatchIds");

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = PluginUtils.realTarget(invocation.getTarget());
        MetaObject metaStatementHandler = SystemMetaObject.forObject(statementHandler);
        MappedStatement mappedStatement = (MappedStatement) metaStatementHandler.getValue("delegate.mappedStatement");


        //判断方法是否标记为忽略当前拦截
        String id = mappedStatement.getId();
        String className = id.substring(0, id.lastIndexOf("."));
        String methodName = id.substring(id.lastIndexOf(".") + 1);
        Class<?> maperClass = Class.forName(className);

        Method[] thisDeclaredMethods = maperClass.getDeclaredMethods();
        List<Method> allDeclaredMethods = new ArrayList<>();
        allDeclaredMethods.addAll(Arrays.asList(thisDeclaredMethods));

        //获取父接口中的方法
        for (Type genericInterface : maperClass.getGenericInterfaces()) {
            if (genericInterface instanceof ParameterizedType) {
                ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
                allDeclaredMethods.addAll(Arrays.asList(Class.forName(parameterizedType.getRawType().getTypeName()).getDeclaredMethods()));
            }
        }

        for (Method mapperMethod : allDeclaredMethods) {
            //表示当前方法具有忽略标记
            if (ignoreMethodNameSet.contains(methodName) || mapperMethod.getName().equals(methodName) && mapperMethod.isAnnotationPresent(IgnoreTenantIsolate.class)) {
                return invocation.proceed();
            }
        }


        // 获取当前用户操作的租户
        String tenantId = Optional.ofNullable(SystemContextHelper.getContextTenant()).map(BaseEntity::getPkid).orElse(null);

        if(BaseEntity.validPrimaryKey(tenantId)){
            //判断是不是SELECT操作
            if (!SqlCommandType.SELECT.equals(mappedStatement.getSqlCommandType())) {
                return invocation.proceed();
            }

            BoundSql boundSql = statementHandler.getBoundSql();
            // 执行的SQL语句
            String originalSql = boundSql.getSql();
            log.debug("租户数据隔离拦截器：原始sql={}", originalSql);

            String finalSql = originalSql;
            try {
                finalSql = SqlOrgIsolateHandle.handleSql(StringUtil.sanitizeSingleSql(originalSql), tenantId);

            } catch (Exception e) {
                throw new RuntimeException(MessageFormat.format("租户数据隔离拦截器，处理SQL失败，原始sql={0}", originalSql), e);
            }

            log.debug("租户数据隔离拦截器：数据隔离sql={}", finalSql);
            metaStatementHandler.setValue("delegate.boundSql.sql", finalSql);
        }



        return invocation.proceed();
    }


    /**
     * 生成拦截对象的代理
     *
     * @param target 目标对象
     * @return 代理对象
     */
    @Override
    public Object plugin(Object target) {
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }

    /**
     * mybatis配置的属性
     *
     * @param properties mybatis配置的属性
     */
    @Override
    public void setProperties(Properties properties) {
    }


    /**
     * 初始化的一些属性
     */
    @PostConstruct
    public void postConstruct() {

        //获取实体类所在包下，所有租户基类的子类
        Set<Class<?>> tenantUnderClassSet = ClassUtil.scanPackageBySuper(SCAN_ENTITY_PACKAGE, SCAN_ENTITY_BASE_CLASS);
        //租户下级实体类对应的表名
        Set<String> tenantTableNameSet = tenantUnderClassSet.parallelStream().filter(aClass -> aClass.isAnnotationPresent(TableName.class)).map(aClass -> {
            TableName table = aClass.getDeclaredAnnotation(TableName.class);
            return table.value();
        }).collect(Collectors.toSet());

        TenantIsolateInterceptor.tenantTableNameSet.addAll(tenantTableNameSet);
    }


    /**
     * 为SQL添加租户数据隔离处理类
     *
     * @author chenjc
     * @return
     * @date 2023/11/20 15:18
     */
    public static class SqlOrgIsolateHandle {

        private static final String TENANT_ISOLATE_CONDITION = BaseTenantEntity.TENANT_ID_COLUMN + " = {0}";

        private static String handleSql(String originalSql, String tenantId) throws JSQLParserException {
            CCJSqlParserManager parserManager = new CCJSqlParserManager();
            Select select = (Select) parserManager.parse(new StringReader(originalSql));

            //单表查询
            if (select instanceof PlainSelect) {

                PlainSelect plainSelect = (PlainSelect) select;
                handlePlainSelect(plainSelect, tenantId);
            }
            //多表查询
            else if (select instanceof SetOperationList) {
                SetOperationList setOperationList = (SetOperationList) select;
                List<Select> selectBodies = Optional.ofNullable(setOperationList.getSelects()).orElseGet(ArrayList::new);

                for (Select body : selectBodies) {
                    handlePlainSelect((PlainSelect) body, tenantId);
                }

            }

            return select.toString();
        }

        public static void handlePlainSelect(PlainSelect plainSelect, String tenantId) {

            //获取查询内容
            FromItem mainFromItem = plainSelect.getFromItem();

            //子查询
            if (mainFromItem instanceof ParenthesedSelect) {

                ParenthesedSelect subSelect = (ParenthesedSelect) mainFromItem;
                Select selectBody = subSelect.getSelect();
                if (selectBody instanceof PlainSelect) {
                    //将子查询递归至一般表，然后按一般表办法处理
                    handlePlainSelect((PlainSelect) selectBody, tenantId);
                }

            }
            //一般表
            else {
                //设置主表的条件
                handleMain(plainSelect, tenantId);
                //设置查询结果的条件
                handleSelectItem(plainSelect, tenantId);
                //设置关联表条件
                handleJoin(plainSelect, tenantId);
                //设置条件
                handleWhere(plainSelect.getWhere(), tenantId);

            }

        }


        @SneakyThrows(Exception.class)
        protected static void handleMain(PlainSelect plainSelect, String tenantId) {

            if (plainSelect.getFromItem() instanceof Table) {

                Table fromItem = (Table) plainSelect.getFromItem();
                String originalTableName = fromItem.getName();
                //如果不是租户下级表，则不需要添加过滤条件
                if (TenantIsolateInterceptor.tenantTableNameSet.contains(originalTableName)) {
                    // 有别名用别名，无别名用表名，防止字段冲突报错
                    Alias fromItemAlias = fromItem.getAlias();
                    String mainTableName = fromItemAlias == null ? originalTableName : fromItemAlias.getName();

                    if (BaseEntity.invalidPrimaryKey(tenantId)) {
                        throw new OtherException("添加租户数据隔离时未获取到当前租户");
                    }

                    String dataSql = mainTableName.concat(".").concat(MessageFormat.format(TENANT_ISOLATE_CONDITION, "'" + tenantId + "'"));

                    if (plainSelect.getWhere() == null) {
                        plainSelect.setWhere(CCJSqlParserUtil.parseCondExpression(dataSql));
                    } else {
                        plainSelect.setWhere(new AndExpression(plainSelect.getWhere(), CCJSqlParserUtil.parseCondExpression(dataSql)));
                    }
                }

            }
        }

        @SneakyThrows(Exception.class)
        protected static void handleJoin(PlainSelect plainSelect, String tenantId) {

            List<Join> joins = Optional.ofNullable(plainSelect.getJoins()).orElseGet(ArrayList::new);

            for (Join join : joins) {
                FromItem rightItem = join.getRightItem();
                //关联的是一张表
                if (rightItem instanceof Table) {
                    Table joinTable = (Table) (rightItem);
                    String originalTableName = joinTable.getName();
                    //如果不是租户下级表，则不需要添加过滤条件
                    if (TenantIsolateInterceptor.tenantTableNameSet.contains(originalTableName)) {
                        // 有别名用别名，无别名用表名，防止字段冲突报错
                        Alias fromItemAlias = joinTable.getAlias();
                        String mainTableName = fromItemAlias == null ? originalTableName : fromItemAlias.getName();

                        if (BaseEntity.invalidPrimaryKey(tenantId)) {
                            throw new OtherException("添加租户数据隔离时未获取到当前租户");
                        }

                        String dataSql = mainTableName.concat(".").concat(MessageFormat.format(TENANT_ISOLATE_CONDITION, "'" + tenantId + "'"));

                        LinkedList<Expression> onExpressions = (LinkedList<Expression>) join.getOnExpressions();
                        Expression last = onExpressions.getLast();
                        onExpressions.clear();
                        onExpressions.add(new AndExpression(last, CCJSqlParserUtil.parseCondExpression(dataSql)));
                    }


                }
                //关联的是一个子查询
                else if (rightItem instanceof ParenthesedSelect) {
                    ParenthesedSelect subSelect = (ParenthesedSelect) (rightItem);
                    Select select = subSelect.getSelect();
                    if (select instanceof PlainSelect) {
                        //每一条子查询又是一条新的sql
                        handlePlainSelect((PlainSelect) select, tenantId);
                    }
                }
            }
        }


        protected static void handleWhere(Expression where, String tenantId) {

            //每条sql的where条件，被分为左右两部分的类似二叉树的结构
            if (where instanceof AndExpression) {
                AndExpression andExpression = (AndExpression) where;
                if (andExpression.getLeftExpression() != null) {
                    handleWhere(andExpression.getLeftExpression(), tenantId);
                }

                if (andExpression.getRightExpression() != null) {
                    handleWhere(andExpression.getRightExpression(), tenantId);
                }
            }

            //一般的条件
            if (where instanceof EqualsTo) {
                EqualsTo equalsTo = (EqualsTo) where;
            }

            //每个where条件的exists表达式又是一条新的sql
            if (where instanceof ExistsExpression) {
                ExistsExpression existsExpression = (ExistsExpression) where;
                handleWhere(existsExpression.getRightExpression(), tenantId);
            }

            //每个where条件的in表达式又是一条新的sql
            if (where instanceof InExpression) {
                InExpression inExpression = (InExpression) where;
                Expression expression = inExpression.getRightExpression();
                if (expression instanceof ParenthesedSelect) {
                    handleWhere(expression, tenantId);
                }

            }


            //子查询条件
            if (where instanceof ParenthesedSelect) {
                ParenthesedSelect parenthesedSelect = (ParenthesedSelect) where;
                Select selectBody = parenthesedSelect.getSelect();
                if (selectBody instanceof PlainSelect) {
                    //每一条子查询又是一条新的sql
                    handlePlainSelect((PlainSelect) selectBody, tenantId);
                }

            }

        }

        protected static void handleSelectItem(PlainSelect plainSelect, String tenantId) {

            if (plainSelect == null) {
                return;
            }

            //设置字段子查询条件
            List<SelectItem<?>> selectItems = plainSelect.getSelectItems();
            selectItems.parallelStream().forEach((e) -> {
                if (e.getExpression() instanceof ParenthesedSelect) {
                    ParenthesedSelect parenthesedSelect = (ParenthesedSelect) e.getExpression();
                    Select select = parenthesedSelect.getSelect();
                    if (select instanceof PlainSelect) {
                        //每一条子查询又是一条新的sql
                        handlePlainSelect((PlainSelect) select, tenantId);
                    }
                }
            });
        }


    }


}
