
/**
 * 重复操作过滤器，在指定时间内触发RUN，将不做响应
 */
class Debounce {
    #_timeLimited = 0;
    /**
     * 
     * @param {时限} timeLimited 
     */
    constructor(timeLimited) {
        this.#_timeLimited = timeLimited;
    }

    #_update_timer = 0;
    /**
     * 执行方法
     * @param {执行的方法} _fun 
     */
    run(_fun) {
        if (this.#_update_timer) {
            clearTimeout(this.#_update_timer);
        }

        this.#_update_timer = setTimeout(((_that) => {
            return () => {
                if (_that.#_update_timer) {
                    clearTimeout(_that.#_update_timer);
                }
                _that.#_update_timer = 0;

                _fun();
            };
        })(this), this.#_timeLimited);
    }
}

export default Debounce;