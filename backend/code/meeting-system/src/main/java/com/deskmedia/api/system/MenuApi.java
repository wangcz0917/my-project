package com.deskmedia.api.system;


import com.deskmedia.base.BaseApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 菜单管理
 *
 * @Author:chenjiacheng
 * @Date:2018/9/10 10:15
 */
@RestController
@RequestMapping("/menu")
public class MenuApi extends BaseApi {

//    @Autowired
//    private MenuService menuService;
//
//    /**
//     * Created with IntelliJ IDEA.
//     * Description: 菜单列表
//     *
//     * @return com.deskmedia.base.ResultBean
//     * @Date:2018/8/28 10:55
//     */
//    @Log(title = "菜单列表", event = LogEvent.search, module = MenuEnum.SYSTEM_MANAGE)
//    @PostMapping("/list")
//    public ResultBean list() {
//
//        JSONArray cascader = new JSONArray();
//
//        Menu topParent = new Menu();
//
//        topParent.setPkid(Menu.MENU_TOP_ID);
//        topParent.setName("系统菜单");
//        topParent.setMenus(menuService.findChildMenuList(topParent.getPkid()));
//        getChilds(topParent, cascader);
//
//        return new ResultBean(cascader);
//    }
//
//
//    /**
//     * Created with IntelliJ IDEA.
//     * Description: 保存菜单
//     * @return com.deskmedia.base.ResultBean
//     * @Date:2018/8/28 10:55
//     */
//    @Log(title = "保存菜单", event = LogEvent.save, module = MenuEnum.SYSTEM_MANAGE)
//    @PostMapping("/save")
//    public ResultBean save(@RequestBody JSONObject params) {
//
//        String parentId = params.getString("parentId");
//        String menuId = params.getString("menuId");
//        String menuName = params.getString("menuName");
//
//        Menu menu = menuService.getById(menuId);
//
//        if (menu == null) {
//
//            List<String> parentIds = new ArrayList<>();
//            parentIds.add("");
//            //获取结构路径
//            getParentIds(parentId, parentIds);
//
//            menu = new Menu();
//            menu.setParentId(parentId);
//            menu.setName(menuName);
//            menu.setCategroy(0);
//            menu.setStatus(MenuStatus.available.getValue());
//            menu.setType(MenuType.custom.getValue());
//            menu.setSort(99);
//            menu.setPath(ArrayUtil.join(parentIds.toArray(), "/") + "/");
//            menu.setDepth(parentIds.size() + 1);
//            menuService.save(menu);
//
//        } else {
//
//            menu.setName(menuName);
//            menuService.updateById(menu);
//        }
//
//        return new ResultBean();
//    }
//
//
//    /**
//     * Created with IntelliJ IDEA.
//     * Description: 删除菜单
//     *
//     * @return com.deskmedia.base.ResultBean
//     * @Date:2018/8/28 10:55
//     */
//    @Log(title = "删除菜单", event = LogEvent.del, module = MenuEnum.SYSTEM_MANAGE)
//    @PostMapping("/del")
//    public ResultBean del(@RequestBody JSONObject param) {
//
//        List<String> menuIds =  Optional.ofNullable(param.getJSONArray("menuIds")).orElseGet(JSONArray::new).toJavaList(String.class);
//        menuService.delAll(menuIds);
//
//        return new ResultBean();
//    }
//
//
//    /**
//     * Created with IntelliJ IDEA.
//     * Description: 获取子节点
//     *
//     * @param menu
//     * @param cascader
//     * @return void
//     * @Author:chenjiacheng
//     * @Date:2018/9/10 10:57
//     */
//    public void getChilds(Menu menu, JSONArray cascader) {
//
//
//        //获取子节点
//        menu.setMenus(menuService.findChildMenuList(menu.getPkid()));
//
//        if (menu.getMenus() == null || menu.getMenus().isEmpty()) {
//
//            JSONObject menuJson = new JSONObject();
//            menuJson.put("menuId", menu.getPkid());
//            menuJson.put("title", menu.getName());
//            menuJson.put("parentId", menu.getParentId());
//            menuJson.put("expand", true);
//            cascader.add(menuJson);
//
//        } else {
//
//            JSONArray array = new JSONArray();
//
//            JSONObject menuJson = new JSONObject();
//
//            menuJson.put("menuId", menu.getPkid());
//            menuJson.put("title", menu.getName());
//            menuJson.put("parentId", menu.getParentId());
//            menuJson.put("expand", true);
//            menuJson.put("children", array);
//
//            menu.getMenus().forEach(menuChild -> getChilds(menuChild, array));
//
//            cascader.add(menuJson);
//        }
//
//
//    }
//
//
//    public void getParentIds(String parentId, List<String> parentIds) {
//
//        Menu menu = menuService.getById(parentId);
//
//        if (menu != null) {
//
//            //判断是否有父级
//            if (menu.getParentId() != null) {
//
//                getParentIds(menu.getParentId(), parentIds);
//            }
//
//            parentIds.add(menu.getPkid());
//        }
//    }

}
