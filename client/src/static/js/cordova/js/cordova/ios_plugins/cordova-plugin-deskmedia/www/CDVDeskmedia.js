cordova.define("cordova-plugin-deskmedia.CDVDeskmedia", 
	function(require, exports, module) {
		var exec = require('cordova/exec');
		

		exports.coolMethod = function (arg0, success, error) {
		    exec(success, error, 'CDVDeskmedia', 'coolMethod', [arg0]);
		};

		module.exports = {
			sayHello:function(msg){
		        console.log("真的调用到了SayHello--");
		        exec(null,null,"CDVDeskmedia","sayHello",[msg]);
		    },

		    //锁定屏幕
		    //"1"锁定 "0"不锁 
		    lockOrientation:function(flag){
		        console.log("lockOrientation");
		        exec(null,null,"CDVDeskmedia","lockOrientation",[flag]);
		    },
		    //屏幕旋转
		    //"1"朝上 "2"朝下 "3"朝左 "4"朝右
		    setOrientation:function(flag){
		        console.log("setOrientation");
		        exec(null,null,"CDVDeskmedia","setOrientation",[flag]);
			},
			//播放流媒体
			startLive:function(url,title){
				console.log("Deskmedia:startLive:"+url);
				exec(null,null,"CDVDeskmedia","startLive",[url]);
				
			},
			//关闭流媒体
			stopLive:function(){
				exec(null,null,"CDVDeskmedia","stopLive",[]);
			},
			openVideoUrl: function (videourl, addSuc, addFailed) {
				cordova.exec(addSuc, addFailed, "CDVDeskmedia", "openVideoUrl", [videourl]);
			},
			closeVideoUrl: function (videourl, addSuc, addFailed) {
				cordova.exec(addSuc, addFailed, "CDVDeskmedia", "closeVideoUrl", [videourl]);
			},
			startAudio:function(url){
				exec(null,null,"CDVDeskmedia","startAudio",[url])
			},
			stopAudio:function() {
				exec(null,null,"CDVDeskmedia","stopAudio",[]);
			},
			//播放视频
			playVideo:function(url,title){
				exec(null,null,"CDVDeskmedia","playVideo",[url,title]);
			},
			stopPlayVideo:function(){
				exec(null,null,"CDVDeskmedia","stopPlayVideo",[]);
			},
			changeVideoProgress:function(progress){
				exec(null,null,"CDVDeskmedia","changeVideoProgress",[progress]);

			},
			videoPause:function(){
				exec(null,null,"CDVDeskmedia","videoPause",[]);
			},
			videoContinue:function(){
				exec(null,null,"CDVDeskmedia","videoContinue",[]);
			},
			videoHideControl:function(isHide){
				exec(null,null,"CDVDeskmedia","videoHideControl",[isHide]);
			},
			exitApp:function(){
				exec(null,null,"CDVDeskmedia","exitApp",[]);
			},
			scanQrCode:function(){
				exec(null,null,"CDVDeskmedia","scanQrCode",[]);
			}
		}

});
