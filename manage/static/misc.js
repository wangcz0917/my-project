var ajaxUrl = "http://192.168.**.**:8074";
// 是否使用配置ip请求,注意开启配置，请设置请求的ip地址
var isIpRequest = false;
// 配置请求的ip地址,如示例:192.168.88.3，若是域名则如：www.baidu.com
var requestIpAddress = "192.168.88.3";
// 判断是否开启配置ip是则使用配置ip请求，否则使用本地ip
var hostname = isIpRequest ? requestIpAddress : window.location.hostname;
// 正则获取请求地址分段
var regExpAddress = new RegExp(/(\w+):\/\/([^/:]+)(:\d*)?/);
// 获取到的地址数组
var arrayAddress = ajaxUrl.match(regExpAddress);
// 判断是否有端口号数据是否为域名访问
if (arrayAddress[3]) {
  // 有端口号的则使用配置端口号的规则
  ajaxUrl = arrayAddress[1] + "://" + hostname + arrayAddress[3] + ajaxUrl.replace(arrayAddress[0], "");
} else {
  // 没有端口号的则使用不配置端口号的规则
  ajaxUrl = arrayAddress[1] + "://" + hostname + ajaxUrl.replace(arrayAddress[0], "");
}
// 后台网页websocket是否使用自定义地址请求
var isAutoIpRequest = false;
// websocket自定义请求的地址，默认为浏览器中的地址，手动设置如："192.168.88.3"
var webSocketAutoIp = window.location.hostname;
