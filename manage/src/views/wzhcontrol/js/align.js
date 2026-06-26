/*! DOM对齐方式 ~ (c) 2021-07-17 zwl */

function AlignUi() {
  // dom
  this.el = "";
  // 工具栏
  this.elBar = "";
  // 选择状态class
  this.selectedEl = "";
  // 偏移量，定位的起初位
  this.movePoint = { t: 0, l: 0 };
  // 列表对象
  this.barBtn = [
    { txt: "左对齐", f: "al",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAwCAYAAABuZUjcAAABFklEQVRoge2ZMQ6CQBBFn2jjEeg8Cq21vY1ei8baWGq7R7FROYRGA6yRGMUx0XEw85LthvDY7E72L70QwhjIqZkBmyzLsE4SpdM4cvPGkSQKX0lfPWCFpCui97i4NoO294UQfib2qrNJZrxsl3vg/OVxBJbAUPJhEvFcqdv0gQkwlRRLxLVb5EhS5F1FGxfXxsW1cXFtXFybvxY/KHg02UqKJOJzoPiY1nNOwApYSIpbg0RkbTFEt4pbvl/xzKmNpcwpHaXL2FLmlFJdFVrMnBJSSTts0vupbr1UKvysoo2La+Pi2ri4Nv95OnzA+c36r2Exc0ooLGVOKbvyD7hnTm063Q6bm8/SWm6lFL9uvmrRG3a9AVwAO6dh1ie4DN8AAAAASUVORK5CYII=" },
    { txt: "垂直对齐", f: "hc",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACYAAAAwCAYAAAB9sggoAAABNElEQVRYhe2ZPQ6CQBBGP1cbj0DnUWip7W30WjTWxlJbjmLjzyE0miWrISMbdnZHwGResglBdnjRHfiECRKpqsoWKACUrtIawDHP86TCJlXMYaUyN8qgGR1IiWWe7cHFxFExLl9d6bqMy5McH9XtzU72fWO2/S/uhCGDEjrvDmAHYE4L+MRKCHVXB1MASwCrULE+pJos6A7tSi4qxkXFuKgYFxXj8ndi1549TnSHT2wD4PZ7HzwA7AFs6Qczz4QDM2GIBEXRAi7xfomN5X+lOJPIjE8R/ylNRL5vG22iscO6FKbHfB9K/ZjBjEzqTUYvF8lrI5HPstB7JRcV46JiXFSMy2jF6JW/7YY8CGaAfB/CzfSY70M527crs4h834Zm/sGREms2kMh6lRJ7N1C9cJOrAXgBRgNkUqz9qesAAAAASUVORK5CYII=" },
    { txt: "右对齐", f: "ar",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAwCAYAAABuZUjcAAABIElEQVRoge2ZsQ6CMBRFr8ri6Ni/YWV2d8HfYnE2js78DMrm6KLBNCkJEuG9wb625J2EhOElnDTppRdWSIC6rq1kAaBytmWWgrjDSpv+fh1ch48ZTJqUxL9QcWnIzel2dBDyPJ98LHfFtwDOAF4AOs/XzUXfLFzxA4A9gI3AyptBXk/CFd/5cZzEUAOaKtKouDQqLo2KS6Pi0ixe/OHZY0xLDXDFTwAuAN5/1ftNY1s8NcRt+U93rI0GUnyuhYQk3c4ZslNSUJ2zcD3Pd5fkXuzOWXGqkiDszhmTdA/pNE6V0F9vO+6gnlWkUXFpVFwaFZdmMX8k2G+u0NgVv0foxeqcR86gIOzOeY30hDhLFmunpNA4FGAYIm1K4n2INADKDzJPYYCiGBplAAAAAElFTkSuQmCC" },
    { txt: "上对齐", f: "at",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAuCAYAAABu3ppsAAABCklEQVRoge2ZTQrCMBBGX8VL9AKeo1sv4MalXqvuPIJd5xzutV5BQSqV0kU1JTaJ08A86CrM8D2aH0gyY8waKIGctKiB3SLR8HSZy8UMgviQtQJ74JZg+Es7hZZAlegUUmZBNgxhjAmSqyiKKP2G2Hah9my4As2P37Wrjd2vxyYw9WzIu9rY/XpsAj670rfa0P16lg4NPtaJhcYj5GRSP4lVQBwVkEYFpFEBaVRAGhWQRgWkUQFpVEAaFZBGBRx5etQ+xgb/JXDyqK3GBl0utkKwAbbA6sdeZ+A4B4E7cIjROLqA7Vo8FLoLSaMC0rgsYpF7f1dsf6D26PnXR3ObwNTX+/fruWcmd4AXyrQ+DaYrMekAAAAASUVORK5CYII=" },
    { txt: "水平对齐", f: "vc",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAmCAYAAACCjRgBAAABRUlEQVRYhe2ZQU7DMBBFX1JUblCpt8m2LEBCYsO2XKtbjtBuc5nSihuwCjJypSp4QmyPbSr5LeP8yXzJk8w4DSP6vjcXNsAOWI/X/+AEbIFD13We0jBaQRWSPFazy5K5RTIQkryG1pu7GYJf20xgcF22WzIaaUvOMaDBPfAKrDxjfQLvwJd0Qy4DJonnQO0D8CItSjWgzVNEvMepxVwGFhHa5dRiLgPJqAZKUw2Uphoozc0baIRm67oxC2nmxhpno+eBmENrh5cP+5BB4WGMYqWIN9icN23E8FKan+Hp1mugMQbegPM/SMaXo5m/zTywd2wh7aJLVsTSqUT0W+gyAjrihdBII2X9kJWmGihNNVCaaqA0uQycIrSTbU4uA6H91tH+bxDJdTbq6rdUSG4g9Z+aOQY0JqpkSDWQrOi0kQwkKzpVgG90nT/pvGRGSAAAAABJRU5ErkJggg==" },
    { txt: "下对齐", f: "ab",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAuCAYAAABu3ppsAAABHElEQVRoge2aPQ6CQBCFH2j0BibehhYLTUxsbPFatB5BWy6DGG9gpcGsFJjhZxf2STJfQsPyNvMF2E0YAtTIsqw8EQNIAazr4y0UABIA1yiKekbtCIWUTfEwmdRL5QZJwKb4IbK9mXcI/DxmAi+fhX+R7sBkUAE2kxfo8hI7YfYVZ6R9ZXQBwxLAEcCqZ+4B4AzgKV3gS6AsYm+Z3QA4SIO+3oGdQ3bbNOhLYOaQXTQN6jLKRgXYqAAbFWCjAmxUgI0KsFEBNirARgXYqACbLh+2KN/9uyLdgcJhzruH+SokgVNbUCA3Tb6x56uQHqGLY59s7PmUvyEYqgHBIjRd+ZtZLqd0lDXHoUNXns3nr4Cp78RBKWC7RrPJASRvn4FRFOEp2lAAAAAASUVORK5CYII=" },
    { txt: "水平等分", f: "vd",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACQAAAAwCAYAAAB5R9gVAAABcUlEQVRYhe2YPU7DQBBGP4xbChokkDgFF3DLBbhAoKRIBS0FBQ0cAOUaIKh8gNwiSkBp0/KnEWvJGWZ31utd0cyTLGXsnfHT2plkdwcCbdvSyVMAM3d1AuC5aRppuMqQelWgGCUf4veYBcbFElUvJESJ0udUouqFhP4FE9IwIY3a9YgofGNT+5NE5RrWCsA3Ozj8+srlZqXqNayh5GqYW9SJMh1buUMev298zWLxt01AeqR9DgAcK2NOWLwAsOZCObgE8ABgV6k1Z/EngGmJr/1thIwE5dyUENobkbtvnVrDhDRMSMOENExIw4Q0TEjDhDRKCH2NyP0oIfQ6IvelxJ/8MwAXbuXR54rFdyxeA3jkQtryJoYNgHthHBe6lmqR0NuIxeJ7P/Ct8YfsCdA7dM4LR7J0m5dZoRl68swQbSZ052kWj3LfXKKWps1N8Z9NypzbLj6sU2uYkIYJaYSEqPd0pDTOpHohoa6D5+rIej0AP+ILTO0YoemfAAAAAElFTkSuQmCC" },
    { txt: "垂直等分", f: "hd",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAkCAYAAADPRbkKAAABbUlEQVRYhe2YMU7DQBBFn8FtOppISNyAM7jNEaihgCJFDpGagoIq10Ck8xk4AhI2RYpwgMTRWmvJRcAzi727VvKk7Tya/72e2VknKMjzvHl4DiyBiSb+F/bAGrgDfrIsUwVfOCScAs89iW80zIBH12AtV8BlT+Lb3PgyEBWjN5C2CjMKtHqaAiqASrg+BjL6pNBQWc0zY2BlO8vYMJpXY6+BxBh4AL4jEKPlC7g3Bt7sdiTCdTuQoFeFBrOujfZUc3T76Fg+RomoOEkDG2A3gJZPlyAXAyWwALYuCY9gxul3W8RqUsekL3adOXk6r5Qhp1XJmSAtYu3E+p9V2HwipAZ8TqxTm0+E1IDvcVucz6WNqn7FKKm0AaMfJRJhl2m/GV87IMojvROHoEtT3a3MDhTKIo2pBsrznXhAujTVd+K0dSf+ixB1IPqspbNQkC7U5ywULS4ncai2ehTpDpSedYmbitSAz05VdxfRk8ABh9+D9VmTI9MAAAAASUVORK5CYII=" },
    { txt: "背景水平对齐", f: "hcb",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAwCAYAAACbm8NsAAACWElEQVRYhe2Yy2oUQRiFP9ODb+AmNzEXQRHxAVxMBBGfQGMcxmHQrWSnC0FwobugOy8hjjEkvkBAXDhv4BURYwST6EtoUApOh/K3i0lXT8+qz65P/3X+r3u6uqrnAJHqdrtu4CFgDTgNrABt4E+9Xo8KHYqFkeaBM8BBoAWcLxJWFOZwj+OBwvRVFUxIFUxIFUxIFUxINa0xubSftScmN70zp4ATRa8sUq7vyRTmLvAG+AA8HOBP5/o8Ut93wG1nXPcKrgFPgKRkkER9rnrevIP5ZArdVmCxRCCXu6g+vj47mIvAD3OiCSyVAJQot2n8n8Ccg/mqDZIFagCdPgIlymsY3/WdcRzpw/pFxo4pnAOe9QHIjV9Wnq8d9XX9/5k5G+4VAmybAZcUFAuUaH88a/xt9dtIDTuNN1WwZfxZBeYFSkEuZIDMqN+est4p31RogVzgnZww9zJAtnTBm7Y49IJzQFcy/HM5Yc5meC3l/6cQzBFNQauXOWFeZXhLyt8XzIRb5zI+Q14At3LC3NA4X+PKn+gFM6nCceOvaVru5oTZ1bgQ0GQIZloFY2bgKnA5AsQCrRp/TP2mLYwzXgOjZsCK3pixID5QQ3m+RtX3aAozJWPEFC5rDSkK4gM1letrRP2nhvQ8WJCOpmC/QHygVgbQMPDcwRzPAGmXAGKBOsY/5mDue8bjkkF8oLb6pVqoATc19X4DH0uGsEBuZ/lAz+77mk68HSCE1d4NqMX+5dVLMbnVF2VIFUxIFUxIFUxIFUxIRWG+m2P7rTVQmAXt0n4BT4H16CTgL8pne8ebUeasAAAAAElFTkSuQmCC" },
    { txt: "背景垂直对齐", f: "vcb",src:"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAkCAYAAADPRbkKAAAB/klEQVRYhd2ZO0sDQRRGT1RsLUUstBBsFAWxs0gRH+nFRjstbUQb/4OWllaiiFiLZWwEUUHRxs7GB8FGLCxUlAt3YFmSze7sXGHzQdidgblzzmYfk02JjKnVam5APzAPPACnWesAc8AwcAw8SUe5XM5cpMtjYkkPcA30ansb2MgwfgtY1/1NFXn3AenwGQSMROBRmK2UY6PwaJ0RTw5vgXugHutLIxGHR+vce3J4C8jXPQu8xfqTJBrBy/gZ39OHHAKSG2A6pUQz+Apwm4MhlwApJczgCSBAC4krS3gCCZAgMRFrB4UnoAAJEi7B4QksgEpUGkiYwGMggEJWIs+JuhU8OZYSrSKwQ8AocAd8GM1jJoBCnxvWb4+UIsvjQkYu4irwDPwW7CPMVRHYBfoKePSFedfiNvqfKYnACvBaQHj5Gbost9GTgp5C7ZE8byWCx+ethOVFPA6sAWOGc5gtJRaAfa3/DSwCRxYTWQgI/AHQGZnjQPeDS4Q+heLwLp3avxB4vqACzeBdTCRCCTSC/wF2dOsSXCKEQDP4JWBVt2YSeQWS4A+1fWgpkUcgDbyLmYSvgKyd9lLCuzST2MuzFvMVGAC6I+1W8C6NJKTOoCeHt4D8uXGh+58p4V2chIyTSB15BekV3yfxFzAFTAKPwEvG8SJxpkf+Upcb2QP8AVZPsB1EDxqrAAAAAElFTkSuQmCC" },
  ];
  // 初始化
  this.init = function (_obj, _bar, _sel) {
    this.el = _obj;
    this.elBar = _bar;
    this.btnUi();
    this.selectedEl = _sel || ".ui-draggable.ui-selected";
  };
  // 对齐按钮
  this.btnUi = function () {
    var that = this;
    //对齐功能按钮
    var sT = "";
    for (var i = 0; i < this.barBtn.length; i++) {
      sT += `<li data-fun='` + this.barBtn[i].f + `''>` + this.barBtn[i].txt + `</li>`
    }
    $(this.elBar).html(sT);
    $(this.elBar + ">li").each(function () {
      $(this).unbind().bind("click", function () {
        var tF = $(this).attr("data-fun");
        that.barFun(tF);
      })
    })
  };
  // 对齐方式
  this.barFun = function (_f, _callback) {
    this.selectedEl = this.selectedEl || ".ui-draggable.ui-selected";
    var allObj = $(this.el + " " + this.selectedEl);
    if (allObj.length > 1 || (_f == "vcb" || _f == "hcb")) {
      var nowItem = [];
      var mPos = { t: 100000, b: -100000, l: 100000, r: -100000 };
      // 对象重组，计算边界值
      allObj.each(function (item) {
        var wT = $(this).width();
        var hT = $(this).height();
        var tT = $(this).position().top;
        var bT = tT + hT;
        var lT = $(this).position().left;
        var rT = lT + wT;
        nowItem.push({ pos: item, w: wT, h: hT, t: tT, l: lT, b: bT, r: rT });
        mPos.t = mPos.t > tT ? tT : mPos.t;
        mPos.b = mPos.b < bT ? bT : mPos.b;
        mPos.l = mPos.l > lT ? lT : mPos.l;
        mPos.r = mPos.r < rT ? rT : mPos.r;
      })

      switch (_f) {
        // 左对齐
        case "al":
          allObj.css({ "left": mPos.l + "px" });
          break;
        // 水平对齐
        case "vc":
          // 中间位置
          var cPos = (mPos.b - mPos.t) / 2 + mPos.t;
          nowItem.forEach(function (item) {
            allObj.eq(item.pos).css({ "top": (cPos - item.h / 2) + "px" });
          })
          break;
        // 右对齐
        case "ar":
          nowItem.forEach(function (item) {
            if (item.r < mPos.r) {
              allObj.eq(item.pos).css({ "left": (mPos.r - item.w) + "px" });
            }
          })
          break;
        // 上对齐
        case "at":
          allObj.css({ "top": mPos.t + "px" });
          break;
        // 垂直对齐
        case "hc":
          // 中间位置
          var cPos = (mPos.r - mPos.l) / 2 + mPos.l;
          nowItem.forEach(function (item) {
            allObj.eq(item.pos).css({ "left": (cPos - item.w / 2) + "px" });
          })
          break;
        // 下对齐
        case "ab":
          nowItem.forEach(function (item) {
            if (item.b < mPos.b) {
              console.log(item.pos)
              allObj.eq(item.pos).css({ "top": (mPos.b - item.h) + "px" });
            }
          })
          break;
        // 水平等分
        case "vd":
          if (nowItem.length > 2) {
            // 排序左边距
            nowItem.sort(this.compare('l'))
            // 所有DOM总宽
            var allW = 0;
            nowItem.forEach(function (item) {
              allW += item.w;
            })
            // 头尾之间的长度
            var allLen = nowItem[nowItem.length - 1].r - nowItem[0].l;
            // 每个DOM之间等分距离
            var lNum = (allLen - allW) / (nowItem.length - 1);

            var nowL = 0;
            nowItem.forEach(function (item, i) {
              if (i > 0) {
                nowL = nowL + lNum;
                allObj.eq(item.pos).css({ "left": nowL + "px" });
                nowL = nowL + item.w;
              }
              else {
                nowL = item.l + item.w;
              }
            })
          }
          else {
            console.log("数量过少，不处理");
          }
          break;
        // 垂直等分
        case "hd":
          if (nowItem.length > 2) {
            // 排序左边距
            nowItem.sort(this.compare('t'))
            // 所有DOM总高
            var allH = 0;
            nowItem.forEach(function (item) {
              allH += item.h;
            })
            // 顶到底之间的高度
            var allLen = nowItem[nowItem.length - 1].b - nowItem[0].t;
            // 每个DOM之间等分距离
            var tNum = (allLen - allH) / (nowItem.length - 1);

            var nowT = 0;
            nowItem.forEach(function (item, i) {
              if (i > 0) {
                nowT = nowT + tNum;
                allObj.eq(item.pos).css({ "top": nowT + "px" });
                nowT = nowT + item.h;
              }
              else {
                nowT = item.t + item.h;
              }
            })
          }
          else {
            console.log("数量过少，不处理");
          }
          break;
        // 背景水平对齐
        case "vcb":
          // 中间位置
          var hT = $(this.el).height() / 2;
          var cPosT = (mPos.b - mPos.t) / 2 + mPos.t;
          // 偏差量
          var moveT = hT - cPosT - this.movePoint.t;

          nowItem.forEach(function (item, i) {
            allObj.eq(item.pos).css({ "top": (item.t + moveT) + "px" });
          })
          break;
        // 背景垂直对齐
        case "hcb":
          // 中间位置
          var wT = $(this.el).width() / 2;
          var cPosL = (mPos.r - mPos.l) / 2 + mPos.l;
          // 偏差量
          var moveL = wT - cPosL - this.movePoint.l;

          nowItem.forEach(function (item, i) {
            allObj.eq(item.pos).css({ "left": (item.l + moveL) + "px" });
          })
          break;
      }
      // 回调
      if (_callback) {
        _callback();
      }
    }
    else {
      console.log("数量过少，不处理");
    }
  };
  // 大小比较，排序用
  this.compare = function (property) {
    return function (a, b) {
      var value1 = a[property];
      var value2 = b[property];
      return value1 - value2;
    }
  };
};

export default AlignUi
