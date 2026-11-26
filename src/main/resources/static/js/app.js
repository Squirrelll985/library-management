document.addEventListener('DOMContentLoaded', function () {
    // 危险操作二次确认
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            if (!window.confirm(el.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    });

    // 提示信息 4 秒后自动淡出
    document.querySelectorAll('.flash').forEach(function (el) {
        setTimeout(function () {
            el.style.transition = 'opacity .4s';
            el.style.opacity = '0';
            setTimeout(function () {
                el.remove();
            }, 400);
        }, 4000);
    });
});
