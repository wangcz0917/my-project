
/**  
 * 节流操作过滤器，在指定时间内限制函数执行次数  
 */  
class Throttle {  
    timeLimit; // 使用更直观的命名  
    lastCallTime = 0; // 上次调用时间  
  
    /**  
     * 构造函数  
     * @param {number} timeLimit - 节流时间间隔（毫秒）  
     */  
    constructor(timeLimit) {  
        this.timeLimit = timeLimit;  
    }  
  
    /**  
     * 执行节流方法  
     * @param {Function} func - 需要节流的函数  
     * @param {...any} args - 传递给函数的参数（可选）  
     */  
    run(func, ...args) {  
        const now = Date.now(); // 当前时间  
  
        // 如果当前时间与上次调用时间之差大于时间限制，则执行函数  
        if (now - this.lastCallTime >= this.timeLimit) {  
            func.apply(this, args); // 使用apply来传递参数（如果需要的话）  
            this.lastCallTime = now; // 更新上次调用时间  
        }  
    }  
}  
  
export default Throttle;  
  