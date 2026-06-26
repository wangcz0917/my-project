const webpack = require('webpack');
const path = require('path');
const packageJson = require('./package.json');
const HtmlWebpackPlugin = require('html-webpack-plugin');
// 克隆
const CopyWebpackPlugin = require('copy-webpack-plugin');
// 压缩打包
const TerserPlugin = require('terser-webpack-plugin');
// 发布压缩包
const FileManagerPlugin = require('filemanager-webpack-plugin');
// 进度条
const WebpackBar = require('webpackbar');
// 编译速度分析
// const SpeedMeasurePlugin = require("speed-measure-webpack-plugin");
// const smp = new SpeedMeasurePlugin();
// 打包体积分析
// const BundleAnalyzerPlugin = require('webpack-bundle-analyzer').BundleAnalyzerPlugin;
// const UglifyJS = require('uglify-js'); //引用uglify-js插件进行压缩混淆代码
const minifyTemp = { // 压缩HTML文件
    //是否对大小写敏感，默认false
    caseSensitive: true,

    //是否简写boolean格式的属性如：disabled="disabled" 简写为disabled  默认false
    collapseBooleanAttributes: true,

    //是否去除空格，默认false
    collapseWhitespace: true,

    //是否压缩html里的css（使用clean-css进行的压缩） 默认值false；
    minifyCSS: true,

    //是否压缩html里的js（使用uglify-js进行的压缩）
    minifyJS: true,

    //Prevents the escaping of the values of attributes
    preventAttributesEscaping: true,

    //是否移除属性的引号 默认false
    removeAttributeQuotes: true,

    //是否移除注释 默认false
    removeComments: true,

    //从脚本和样式删除的注释 默认false
    removeCommentsFromCDATA: true,

    //是否删除空属性，默认false
    removeEmptyAttributes: true,

    //若开启此项，生成的html中没有 body 和 head，html也未闭合
    removeOptionalTags: false,

    //删除多余的属性
    removeRedundantAttributes: true,

    //删除script的类型属性，在h5下面script的type默认值：text/javascript 默认值false
    removeScriptTypeAttributes: true,

    //删除style的类型属性， type="text/css" 同上
    removeStyleLinkTypeAttributes: true,

    //使用短的文档类型，默认false
    useShortDoctype: true,
};
// 运行环境
const env = process.env.NODE_ENV;
const buildEnvType = JSON.stringify(process.env.NODE_TYPE);
const buildEnvOnline = JSON.stringify(process.env.NODE_TYPE_INTO) ? true : false ;
const buildEnvIsDemo = JSON.stringify(process.env.NODE_TYPE_ISDEMO) ? true : false ;
const isHideLogo = JSON.stringify(process.env.HIDE_LOGO) ? true : false ;
const version = JSON.stringify(packageJson.version);
const description = JSON.stringify(packageJson.description);
// 过滤要复制的静态文件
let copyStaticFile = function () {
    let pathArr = [
        // {
        //     from: 'src/static/**/*.js',
        //     to: 'static/',
        //     transform(content, path) {
        //         // 混淆
        //         return UglifyJS.minify(content.toString()).code;
        //     },
        //     // 除服务器配置文件
        //     ignore: ['setting.js']
        // }
        {
            from: 'src/static/images',
            to: 'static/images'
        },
        {
            from: 'src/static/js/cordova',
            to: 'static/js/cordova'
        },
        {
            from: 'src/static/js/splitword/dict.txt',
            to: 'static/js/splitword/dict.txt'
        },
        // {
        //     from: 'src/static/js/wangEditor',
        //     to: 'static/js/wangEditor'
        // },
        {
            from: 'src/static/js/easyplayer',
            to: 'static/js/easyplayer'
        },
        // IOS需要 检测在线服务
        {
            from: 'src/static/blank.gif',
            to: 'images/blank.gif'
        },
        // 如果没有xls
        // {
        //     from: 'src/static/temp/file',
        //     to: 'static/temp/file'
        // },
        // 如果没有呼叫服务图标
        // {
        //     from: 'src/static/temp/call',
        //     to: 'static/temp/call'
        // },
        // 如果要调试会议纪要
        // {
        //     from: 'src/static/temp/test.mp3',
        //     to: 'static/temp/test.mp3'
        // }
    ];
    // pdf内容复制过滤
    if (buildEnvType == '"node"' || buildEnvType == '"bigscreen"') {
        // pathArr.push({
        //     from: 'src/static/js/pdf2/',
        //     to: 'static/js/pdf2/'
        // })
        pathArr.push({
            from: 'src/static/js/mupdf/',
            to: 'static/js/mupdf/'
        })
        pathArr.push({
            from: 'src/static/js/mupdfgc/',
            to: 'static/js/mupdfgc/'
        })
        pathArr.push({
            from: 'src/static/js/easyplayer/',
            to: 'static/js/easyplayer/'
        })
        // pathArr.push({
        //     from: 'src/static/js/pdf/build/',
        //     to: 'static/js/pdf/build/',
        //     transform(content, path) {
        //         // 混淆
        //         // if (env == 'development') {
        //         return content;
        //         // }
        //         // else {
        //         //     return UglifyJS.minify(content.toString()).code;
        //         // }
        //     }
        // })
    }
    return pathArr;
}

// module.exports = smp.wrap({
module.exports = {
    entry: {
        main: path.resolve(__dirname, 'src/main.js'),
        srsmain: path.resolve(__dirname, 'src/view/components/srs2/main.js'),
        setting: path.resolve(__dirname, 'src/assets/js/ajaxdata/setting.js')
    },
    // 是否开启map调试
    devtool: env == "development" ? 'source-map' : false,
    // 打包客户端内测时，可使用以下方式进行调试 客户端离线调试自带解析文件，包会变大
    // devtool: 'inline-source-map',
    // 单文件报警的限制大小调到 300kb,入口文件报警限制大小调到 500kb
    performance: {
        hints: 'warning',
        // 整数类型（以字节为单位）
        maxAssetSize: 30000000,
        // 整数类型（以字节为单位）
        maxEntrypointSize: 50000000
    },
    plugins: [
        new HtmlWebpackPlugin({
            title: 'index',
            filename: 'index.html',
            //这样资源扩展名后面会增加hash值
            hash: true,
            //按数组顺序来插入js文件
            chunks: ["manifest", "vendor", "commons", "main", "setting"],
            minify: minifyTemp,
            template: path.resolve(__dirname, "src/index.html")
        }),
        new HtmlWebpackPlugin({
            title: 'srs',
            filename: 'srs.html',
            //这样资源扩展名后面会增加hash值
            hash: true,
            //按数组顺序来插入js文件
            chunks: ["srsmain"],
            minify: minifyTemp,
            template: path.resolve(__dirname, "src/view/components/srs2/index.html")
        }),
        new webpack.ProvidePlugin({
            $: "jquery",
            jQuery: "jquery",
            jquery: "jquery",
            "window.jQuery": "jquery",
            "window.$": "jquery"
        }),
        // 运行 打包 区分终端类型
        new webpack.DefinePlugin({
            buildEnvType: buildEnvType,
            buildEnvOnline: buildEnvOnline,
            buildEnvIsDemo: buildEnvIsDemo,
            isHideLogo: isHideLogo,
            buildVersion: version,
            buildTitle: description
        }),
        // 文件克隆
        new CopyWebpackPlugin({ patterns: copyStaticFile() }),
        // 排除目录 参数不可为空
        new webpack.IgnorePlugin({
            resourceRegExp: /^\.\/locale$/,
            // contextRegExp: /moment$/

            // 单独排除view/node
            // resourceRegExp: /view\/node/,
            // 一起排除view/node、view/bigscreen、view/doorplate
            // resourceRegExp: /view\/(node|bigscreen|doorplate)/,

            // resourceRegExp: /view\/(waitscreen)/,
        }),
        // 进度条
        new WebpackBar({
            color: '#85d',
            basic: false,
            profile: false,
        }),
        // 打包体积分析
        // new BundleAnalyzerPlugin(),
        new FileManagerPlugin({
            events: {
                onEnd: {
                    // 指定压缩后的文件路径和要压缩的资源
                    archive: [
                        {
                            // 源目录，即Webpack打包输出的目录
                            source: "./dist/" + (process.env.NODE_TYPE).replace(/"/g, '') + "",
                            // 目标压缩文件路径
                            destination: "./dist/" + (process.env.NODE_TYPE).replace(/"/g, '') + "-V" + (packageJson.version).replace(/"/g, '') + ".zip"
                        }
                    ]
                }
            }
        })
    ],
    //运行环境
    mode: env,
    output: {
        clean: true, // 启用自动清理
        filename: '[name].[fullhash:8].js',
        publicPath: env == "development" ? '/' : "./",
        path: path.resolve(__dirname, "dist/" + (process.env.NODE_TYPE).replace(/"/g, '')),
        environment: {
            arrowFunction: false, // 禁用箭头函数（可选）
            const: false          // 禁用const（可选）
        }
    },
    optimization: {
        minimize: true,
        minimizer: [
            new TerserPlugin({
                // 可以在这里配置terserOptions等选项  
                terserOptions: {
                    compress: {
                        // 移除console语句  
                        drop_console: true,
                        // 其他压缩选项...  
                    },
                    format: {
                        // 移除所有注释  
                        comments: false,
                        // 其他格式化选项...  
                    },
                    // 其他terser选项...  
                },
                // 是否提取注释到单独的文件
                extractComments: false,
                // 是否并行运行压缩，以提高构建速度
                parallel: true
            }),
        ],
        splitChunks: {
            // include all types of chunks
            chunks: 'all',
            // 重复打包问题
            cacheGroups: {
                vendors: { // node_modules里的代码
                    test: /[\\/]node_modules[\\/]/,
                    chunks: "all",
                    // name: 'vendors', 一定不要定义固定的name
                    priority: 10, // 优先级
                    enforce: true
                }
            }
        },
        runtimeChunk: 'single'
    },
    module: {
        noParse: [/xx\.min\.js$/],
        rules: [
            {
                test: /\.css$/,
                use: [
                    'style-loader',
                    'css-loader'
                ]
            },
            {
                test: /\.less$/,
                use: [
                    'style-loader',
                    'css-loader',
                    {
                        loader: 'postcss-loader',
                        options: {
                            postcssOptions: {
                                plugins: [require('autoprefixer')]
                            }
                        }
                    },
                    "less-loader", {
                        //加载公共LESS
                        loader: 'style-resources-loader',
                        options: {
                            patterns: path.resolve(__dirname, './src/assets/css/preboot.less')
                        }
                    }
                ]
            },
            {
                test: /\.(svg|png|jpg|jpeg|gif|bmp|webp)$/i, // 匹配你想要内联的文件类型  
                type: 'asset/inline',
                // 可以选择性地添加其他选项，如 parser 配置  
                parser: {
                    dataUrlCondition: {
                        maxSize: 1600 * 1024, // 设置内联的最大文件大小（以字节为单位），默认为 8KB  
                    },
                },
            },
            {
                test: /\.(mp4|webm|ogg|mp3|wav|flac|aac)$/i, // 处理媒体文件  
                type: 'asset/resource'
            },
            {
                test: /\.(woff2?|woff|svg|eot|ttf|otf)$/i, // 处理字体文件  
                type: 'asset/resource'
            },
            {
                test: /\.(htm|html)$/,
                loader: 'html-loader'
            },
            {
                test: /\.js$/, //babel转化es6到es5
                exclude: [
                    /node_modules/,
                    /src[\\\/]assets[\\\/]js[\\\/]lib/,
                    /src[\\\/]view[\\\/]components[\\\/]files[\\\/]blank[\\\/]js[\\\/]lib/,
                    /src[\\\/]view[\\\/]components[\\\/]files[\\\/]file[\\\/]js[\\\/]build/,
                    /src[\\\/]view[\\\/]components[\\\/]files[\\\/]img[\\\/]js[\\\/]openseadragon/,
                    /src[\\\/]view[\\\/]components[\\\/]files[\\\/]mupdf[\\\/]js[\\\/]lib/,
                    /src[\\\/]view[\\\/]components[\\\/]srs[\\\/]js[\\\/]lib/,
                    /src[\\\/]view[\\\/]module[\\\/]summaryCon[\\\/]js[\\\/]lib/,

                    // 后期看是否需要转化
                    // /src[\\\/]components/,
                    // /src[\\\/]static/,
                    // /src[\\\/]store/,
                    // /src[\\\/]view/
                ],
                use: {
                    loader: "babel-loader",
                    options: {
                        presets: [
                            [
                                "@babel/preset-env",
                                {
                                    "useBuiltIns": "entry",
                                    "corejs": {
                                        "version": "3",
                                        "proposal": true
                                    },
                                    "targets": {
                                        "safari": "10"
                                    }
                                }
                            ]
                        ],
                        "plugins": [
                            ["@babel/plugin-transform-runtime", {
                                corejs: 3, // 启用corejs3运行时
                                helpers: true,
                                regenerator: true
                            }]
                        ]
                    }
                }
            }
        ]
    }
};