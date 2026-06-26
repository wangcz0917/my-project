window.cordova.define('cordova/plugin_list', function (require, exports, module) {
  module.exports = [
    {
      "id": "com-badrit-macaddress.MacAddress",
      "file": "./static/js/cordova/js/cordova/az_plugins/com-badrit-macaddress/www/MacAddress.js",
      "pluginId": "com-badrit-macaddress",
      "clobbers": [
        "window.MacAddress"
      ]
    },
    {
      "id": "cordova-plugin-camera.Camera",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-camera/www/CameraConstants.js",
      "pluginId": "cordova-plugin-camera",
      "clobbers": [
        "Camera"
      ]
    },
    {
      "id": "cordova-plugin-camera.CameraPopoverOptions",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-camera/www/CameraPopoverOptions.js",
      "pluginId": "cordova-plugin-camera",
      "clobbers": [
        "CameraPopoverOptions"
      ]
    },
    {
      "id": "cordova-plugin-camera.camera",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-camera/www/Camera.js",
      "pluginId": "cordova-plugin-camera",
      "clobbers": [
        "navigator.camera"
      ]
    },
    {
      "id": "cordova-plugin-camera.CameraPopoverHandle",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-camera/www/CameraPopoverHandle.js",
      "pluginId": "cordova-plugin-camera",
      "clobbers": [
        "CameraPopoverHandle"
      ]
    },
    {
      "id": "cordova.custom.plugins.exitapp.exitApp",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova.custom.plugins.exitapp/www/ExitApp.js",
      "pluginId": "cordova.custom.plugins.exitapp",
      "merges": [
        "navigator.app"
      ]
    },
    {
      "id": "cordova-plugin-android-fingerprint-auth.FingerprintAuth",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-android-fingerprint-auth/www/FingerprintAuth.js",
      "pluginId": "cordova-plugin-android-fingerprint-auth",
      "clobbers": [
        "FingerprintAuth"
      ]
    },
    {
      "id": "cordova-plugin-appversion.RareloopAppVersion",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-appversion/www/app-version.js",
      "pluginId": "cordova-plugin-appversion",
      "clobbers": [
        "AppVersion"
      ]
    },
    {
      "id": "cordova-plugin-app-update.AppUpdate",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-app-update/www/AppUpdate.js",
      "pluginId": "cordova-plugin-app-update",
      "clobbers": [
        "AppUpdate"
      ]
    },
    {
      "id": "cordova-plugin-battery-status.battery",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-battery-status/www/battery.js",
      "pluginId": "cordova-plugin-battery-status",
      "clobbers": [
        "navigator.battery"
      ]
    },
    {
      "id": "cordova-plugin-chrome-apps-common.events",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-common/events.js",
      "pluginId": "cordova-plugin-chrome-apps-common",
      "clobbers": [
        "chrome.Event"
      ]
    },
    {
      "id": "cordova-plugin-chrome-apps-common.errors",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-common/errors.js",
      "pluginId": "cordova-plugin-chrome-apps-common"
    },
    {
      "id": "cordova-plugin-chrome-apps-common.stubs",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-common/stubs.js",
      "pluginId": "cordova-plugin-chrome-apps-common"
    },
    {
      "id": "cordova-plugin-chrome-apps-common.helpers",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-common/helpers.js",
      "pluginId": "cordova-plugin-chrome-apps-common"
    },
    {
      "id": "cordova-plugin-chrome-apps-sockets-tcp.sockets.tcp",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-sockets-tcp/sockets.tcp.js",
      "pluginId": "cordova-plugin-chrome-apps-sockets-tcp",
      "clobbers": [
        "chrome.sockets.tcp"
      ]
    },
    {
      "id": "cordova-plugin-chrome-apps-sockets-tcpserver.sockets.tcpServer",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-sockets-tcpserver/sockets.tcpServer.js",
      "pluginId": "cordova-plugin-chrome-apps-sockets-tcpserver",
      "clobbers": [
        "chrome.sockets.tcpServer"
      ]
    },
    {
      "id": "cordova-plugin-chrome-apps-sockets-udp.sockets.udp",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-chrome-apps-sockets-udp/sockets.udp.js",
      "pluginId": "cordova-plugin-chrome-apps-sockets-udp",
      "clobbers": [
        "chrome.sockets.udp"
      ]
    },
    {
      "id": "cordova-plugin-device.device",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device/www/device.js",
      "pluginId": "cordova-plugin-device",
      "clobbers": [
        "device"
      ]
    },
    {
      "id": "cordova-plugin-device-motion.Acceleration",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device-motion/www/Acceleration.js",
      "pluginId": "cordova-plugin-device-motion",
      "clobbers": [
        "Acceleration"
      ]
    },
    {
      "id": "cordova-plugin-device-motion.accelerometer",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device-motion/www/accelerometer.js",
      "pluginId": "cordova-plugin-device-motion",
      "clobbers": [
        "navigator.accelerometer"
      ]
    },
    {
      "id": "cordova-plugin-device-orientation.CompassError",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device-orientation/www/CompassError.js",
      "pluginId": "cordova-plugin-device-orientation",
      "clobbers": [
        "CompassError"
      ]
    },
    {
      "id": "cordova-plugin-device-orientation.CompassHeading",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device-orientation/www/CompassHeading.js",
      "pluginId": "cordova-plugin-device-orientation",
      "clobbers": [
        "CompassHeading"
      ]
    },
    {
      "id": "cordova-plugin-device-orientation.compass",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-device-orientation/www/compass.js",
      "pluginId": "cordova-plugin-device-orientation",
      "clobbers": [
        "navigator.compass"
      ]
    },
    {
      "id": "cordova-plugin-dialogs.notification",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-dialogs/www/notification.js",
      "pluginId": "cordova-plugin-dialogs",
      "merges": [
        "navigator.notification"
      ]
    },
    {
      "id": "cordova-plugin-dialogs.notification_android",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-dialogs/www/android/notification.js",
      "pluginId": "cordova-plugin-dialogs",
      "merges": [
        "navigator.notification"
      ]
    },
    {
      "id": "cordova-plugin-file.DirectoryEntry",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/DirectoryEntry.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.DirectoryEntry"
      ]
    },
    {
      "id": "cordova-plugin-file.DirectoryReader",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/DirectoryReader.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.DirectoryReader"
      ]
    },
    {
      "id": "cordova-plugin-file.Entry",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/Entry.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.Entry"
      ]
    },
    {
      "id": "cordova-plugin-file.File",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/File.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.File"
      ]
    },
    {
      "id": "cordova-plugin-file.FileEntry",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileEntry.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileEntry"
      ]
    },
    {
      "id": "cordova-plugin-file.FileError",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileError.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileError"
      ]
    },
    {
      "id": "cordova-plugin-file.FileReader",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileReader.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileReader"
      ]
    },
    {
      "id": "cordova-plugin-file.FileSystem",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileSystem.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileSystem"
      ]
    },
    {
      "id": "cordova-plugin-file.FileUploadOptions",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileUploadOptions.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileUploadOptions"
      ]
    },
    {
      "id": "cordova-plugin-file.FileUploadResult",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileUploadResult.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileUploadResult"
      ]
    },
    {
      "id": "cordova-plugin-file.FileWriter",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/FileWriter.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.FileWriter"
      ]
    },
    {
      "id": "cordova-plugin-file.Flags",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/Flags.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.Flags"
      ]
    },
    {
      "id": "cordova-plugin-file.LocalFileSystem",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/LocalFileSystem.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.LocalFileSystem"
      ],
      "merges": [
        "window"
      ]
    },
    {
      "id": "cordova-plugin-file.Metadata",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/Metadata.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.Metadata"
      ]
    },
    {
      "id": "cordova-plugin-file.ProgressEvent",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/ProgressEvent.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.ProgressEvent"
      ]
    },
    {
      "id": "cordova-plugin-file.fileSystems",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/fileSystems.js",
      "pluginId": "cordova-plugin-file"
    },
    {
      "id": "cordova-plugin-file.requestFileSystem",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/requestFileSystem.js",
      "pluginId": "cordova-plugin-file",
      "clobbers": [
        "window.requestFileSystem"
      ]
    },
    {
      "id": "cordova-plugin-file.resolveLocalFileSystemURI",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/resolveLocalFileSystemURI.js",
      "pluginId": "cordova-plugin-file",
      "merges": [
        "window"
      ]
    },
    {
      "id": "cordova-plugin-file.isChrome",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/browser/isChrome.js",
      "pluginId": "cordova-plugin-file",
      "runs": true
    },
    {
      "id": "cordova-plugin-file.androidFileSystem",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/android/FileSystem.js",
      "pluginId": "cordova-plugin-file",
      "merges": [
        "FileSystem"
      ]
    },
    {
      "id": "cordova-plugin-file.fileSystems-roots",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/fileSystems-roots.js",
      "pluginId": "cordova-plugin-file",
      "runs": true
    },
    {
      "id": "cordova-plugin-file.fileSystemPaths",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file/www/fileSystemPaths.js",
      "pluginId": "cordova-plugin-file",
      "merges": [
        "cordova"
      ],
      "runs": true
    },
    {
      "id": "cordova-plugin-file-transfer.FileTransferError",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file-transfer/www/FileTransferError.js",
      "pluginId": "cordova-plugin-file-transfer",
      "clobbers": [
        "window.FileTransferError"
      ]
    },
    {
      "id": "cordova-plugin-file-transfer.FileTransfer",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-file-transfer/www/FileTransfer.js",
      "pluginId": "cordova-plugin-file-transfer",
      "clobbers": [
        "window.FileTransfer"
      ]
    },
    {
      "id": "cordova-plugin-fullscreen.AndroidFullScreen",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-fullscreen/www/AndroidFullScreen.js",
      "pluginId": "cordova-plugin-fullscreen",
      "clobbers": [
        "AndroidFullScreen"
      ]
    },
    {
      "id": "cordova-plugin-inappbrowser.inappbrowser",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-inappbrowser/www/inappbrowser.js",
      "pluginId": "cordova-plugin-inappbrowser",
      "clobbers": [
        "cordova.InAppBrowser.open",
        "window.open"
      ]
    },
    {
      "id": "cordova-plugin-keyboard.keyboard",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-keyboard/www/keyboard.js",
      "pluginId": "cordova-plugin-keyboard",
      "clobbers": [
        "window.Keyboard"
      ]
    },
    {
      "id": "cordova-plugin-media.MediaError",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media/www/MediaError.js",
      "pluginId": "cordova-plugin-media",
      "clobbers": [
        "window.MediaError"
      ]
    },
    {
      "id": "cordova-plugin-media.Media",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media/www/Media.js",
      "pluginId": "cordova-plugin-media",
      "clobbers": [
        "window.Media"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.CaptureAudioOptions",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/CaptureAudioOptions.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "CaptureAudioOptions"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.CaptureImageOptions",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/CaptureImageOptions.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "CaptureImageOptions"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.CaptureVideoOptions",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/CaptureVideoOptions.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "CaptureVideoOptions"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.CaptureError",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/CaptureError.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "CaptureError"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.MediaFileData",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/MediaFileData.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "MediaFileData"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.MediaFile",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/MediaFile.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "MediaFile"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.helpers",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/helpers.js",
      "pluginId": "cordova-plugin-media-capture",
      "runs": true
    },
    {
      "id": "cordova-plugin-media-capture.capture",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/capture.js",
      "pluginId": "cordova-plugin-media-capture",
      "clobbers": [
        "navigator.device.capture"
      ]
    },
    {
      "id": "cordova-plugin-media-capture.init",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-media-capture/www/android/init.js",
      "pluginId": "cordova-plugin-media-capture",
      "runs": true
    },
    {
      "id": "cordova-plugin-network-information.network",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-network-information/www/network.js",
      "pluginId": "cordova-plugin-network-information",
      "clobbers": [
        "navigator.connection",
        "navigator.network.connection"
      ]
    },
    {
      "id": "cordova-plugin-network-information.Connection",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-network-information/www/Connection.js",
      "pluginId": "cordova-plugin-network-information",
      "clobbers": [
        "Connection"
      ]
    },
    {
      "id": "cordova-plugin-ping.ping",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-ping/www/ping.js",
      "pluginId": "cordova-plugin-ping",
      "clobbers": [
        "Ping"
      ]
    },
    {
      "id": "es6-promise-plugin.Promise",
      "file": "./static/js/cordova/js/cordova/az_plugins/es6-promise-plugin/www/promise.js",
      "pluginId": "es6-promise-plugin",
      "runs": true
    },
    {
      "id": "cordova-plugin-screen-orientation.screenorientation",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-screen-orientation/www/screenorientation.js",
      "pluginId": "cordova-plugin-screen-orientation",
      "clobbers": [
        "cordova.plugins.screenorientation"
      ]
    },
    {
      "id": "cordova-plugin-splashscreen.SplashScreen",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-splashscreen/www/splashscreen.js",
      "pluginId": "cordova-plugin-splashscreen",
      "clobbers": [
        "navigator.splashscreen"
      ]
    },
    {
      "id": "cordova-plugin-sqlite-2.sqlitePlugin",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-sqlite-2/dist/sqlite-plugin.js",
      "pluginId": "cordova-plugin-sqlite-2",
      "clobbers": [
        "sqlitePlugin"
      ]
    },
    {
      "id": "cordova-plugin-deskmedia.DeskmediaPlugin",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-deskmedia/DeskmediaPlugin.js",

      "clobbers": [
        "DeskmediaPlugin"
      ]
    },
    {
      "id": "cordova-plugin-deskmedia.DeskmediaDoorPlugin",
      "file": "./static/js/cordova/js/cordova/az_plugins/cordova-plugin-deskmedia/DeskmediaDoorPlugin.js",

      "clobbers": [
        "DeskmediaDoorPlugin"
      ]
    }
  ];

  module.exports.metadata =
  // TOP OF METADATA
  {
    "cordova-plugin-whitelist": "1.3.3",
    "cordova-plugin-console": "1.1.0",
    "com-badrit-macaddress": "0.2.0",
    "cordova-plugin-camera": "4.0.3",
    "cordova.custom.plugins.exitapp": "1.0.0",
    "cordova-plugin-android-fingerprint-auth": "1.4.5",
    "cordova-plugin-appversion": "1.0.0",
    "cordova-plugin-app-update": "1.6.0",
    "cordova-plugin-battery-status": "2.0.2",
    "cordova-plugin-chrome-apps-common": "1.0.7",
    "cordova-plugin-chrome-apps-sockets-tcp": "1.3.7",
    "cordova-plugin-chrome-apps-sockets-tcpserver": "1.2.4",
    "cordova-plugin-chrome-apps-sockets-udp": "1.3.0",
    "cordova-plugin-device": "2.0.2",
    "cordova-plugin-device-motion": "2.0.1",
    "cordova-plugin-device-orientation": "2.0.1",
    "cordova-plugin-dialogs": "2.0.1",
    "cordova-plugin-file": "6.0.1",
    "cordova-plugin-file-transfer": "1.7.1",
    "cordova-plugin-fullscreen": "1.1.0",
    "cordova-plugin-inappbrowser": "3.0.0",
    "cordova-plugin-keyboard": "1.2.0",
    "cordova-plugin-media": "5.0.2",
    "cordova-plugin-media-capture": "3.0.2",
    "cordova-plugin-network-information": "2.0.1",
    "cordova-plugin-ping": "0.3.1",
    "es6-promise-plugin": "4.2.2",
    "cordova-plugin-screen-orientation": "3.0.1",
    "cordova-plugin-splashscreen": "5.0.2",
    "cordova-plugin-sqlite-2": "1.0.4",
    "cordova-plugin-vibration": "3.1.0",
    //  "cordova-plugin-x5-webview": "3.1.0",
    "cordova-plugin-deskmedia": "1.0.0"
  };
  // BOTTOM OF METADATA
});