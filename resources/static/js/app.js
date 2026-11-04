window.App = (function () {
    var TOAST_LIMIT = 3;
    var TOAST_DURATION = 2600;

    function esc(text) {
        if (text === null || text === undefined) {
            return '';
        }
        return String(text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    async function api(url, options) {
        var opts = Object.assign({}, options || {});
        opts.headers = Object.assign({}, opts.headers || {});
        if (opts.body && typeof opts.body !== 'string') {
            opts.headers['Content-Type'] = 'application/json';
            opts.body = JSON.stringify(opts.body);
        }
        var response = await fetch(url, opts);
        if (response.status === 401) {
            location.href = '/login';
            throw new Error('未登录');
        }
        if (response.status === 403) {
            throw new Error('没有访问权限');
        }
        var payload = null;
        try {
            payload = await response.json();
        } catch (e) {
            payload = null;
        }
        if (!response.ok) {
            throw new Error((payload && payload.message) || ('请求失败：' + response.status));
        }
        if (payload && payload.code !== 200) {
            throw new Error(payload.message || '请求失败');
        }
        return payload ? payload.data : null;
    }

    /* ---------------- Toast ---------------- */

    function toastStack() {
        var stack = document.querySelector('.toast-stack');
        if (!stack) {
            stack = document.createElement('div');
            stack.className = 'toast-stack';
            document.body.appendChild(stack);
        }
        return stack;
    }

    function dismissToast(box) {
        if (!box || box.dataset.leaving === '1') {
            return;
        }
        box.dataset.leaving = '1';
        box.classList.remove('is-in');
        box.classList.add('is-out');
        setTimeout(function () {
            box.remove();
        }, 160);
    }

    function toast(message, type) {
        var stack = toastStack();
        var box = document.createElement('div');
        box.className = 'toast' + (type ? ' ' + type : '');
        box.innerHTML = '<span class="dot"></span><span>' + esc(message) + '</span>';
        box.title = '点击关闭';
        box.addEventListener('click', function () {
            dismissToast(box);
        });
        box.addEventListener('mouseenter', function () {
            clearTimeout(box._timer);
        });
        box.addEventListener('mouseleave', function () {
            box._timer = setTimeout(function () {
                dismissToast(box);
            }, 1200);
        });
        stack.appendChild(box);

        var boxes = stack.querySelectorAll('.toast');
        if (boxes.length > TOAST_LIMIT) {
            dismissToast(boxes[0]);
        }

        requestAnimationFrame(function () {
            requestAnimationFrame(function () {
                box.classList.add('is-in');
            });
        });
        box._timer = setTimeout(function () {
            dismissToast(box);
        }, TOAST_DURATION);
    }

    /* ---------------- 对话框 ---------------- */

    function confirmDialog(options) {
        var opts = options || {};
        return new Promise(function (resolve) {
            var previous = document.activeElement;
            var mask = document.createElement('div');
            mask.className = 'dialog-mask';
            mask.innerHTML = ''
                + '<div class="dialog" role="dialog" aria-modal="true">'
                + '  <h4>' + esc(opts.title || '请确认') + '</h4>'
                + '  <p>' + esc(opts.message || '') + '</p>'
                + '  <div class="dialog-actions">'
                + '    <button type="button" class="btn" data-act="cancel">' + esc(opts.cancelText || '取消') + '</button>'
                + '    <button type="button" class="btn ' + (opts.danger ? 'btn-danger is-confirm' : 'btn-primary') + '" data-act="ok">'
                + esc(opts.okText || '确认') + '</button>'
                + '  </div>'
                + '</div>';
            document.body.appendChild(mask);
            document.body.classList.add('has-dialog');

            var okBtn = mask.querySelector('[data-act="ok"]');
            var cancelBtn = mask.querySelector('[data-act="cancel"]');
            var closing = false;

            function close(result) {
                if (closing) {
                    return;
                }
                closing = true;
                document.removeEventListener('keydown', onKey, true);
                mask.classList.remove('is-in');
                document.body.classList.remove('has-dialog');
                setTimeout(function () {
                    mask.remove();
                    if (previous && previous.focus) {
                        previous.focus();
                    }
                    resolve(result);
                }, 160);
            }

            function onKey(event) {
                if (event.key === 'Escape') {
                    event.preventDefault();
                    close(false);
                } else if (event.key === 'Enter') {
                    event.preventDefault();
                    close(true);
                } else if (event.key === 'Tab') {
                    var focusables = [cancelBtn, okBtn];
                    var index = focusables.indexOf(document.activeElement);
                    event.preventDefault();
                    var next = event.shiftKey ? index - 1 : index + 1;
                    if (next < 0) {
                        next = focusables.length - 1;
                    }
                    if (next >= focusables.length) {
                        next = 0;
                    }
                    focusables[next].focus();
                }
            }

            okBtn.addEventListener('click', function () {
                close(true);
            });
            cancelBtn.addEventListener('click', function () {
                close(false);
            });
            mask.addEventListener('mousedown', function (event) {
                if (event.target === mask) {
                    close(false);
                }
            });
            document.addEventListener('keydown', onKey, true);

            requestAnimationFrame(function () {
                requestAnimationFrame(function () {
                    mask.classList.add('is-in');
                    okBtn.focus();
                });
            });
        });
    }

    /* ---------------- 加载态 ---------------- */

    function setBusy(button, busy, busyText) {
        if (!button) {
            return;
        }
        if (busy) {
            if (!button.dataset.originalHtml) {
                button.dataset.originalHtml = button.innerHTML;
                button.dataset.wasDisabled = button.disabled ? '1' : '0';
            }
            button.classList.add('is-loading');
            button.disabled = true;
            if (busyText) {
                button.textContent = busyText;
            }
        } else {
            button.classList.remove('is-loading');
            button.disabled = button.dataset.wasDisabled === '1';
            if (button.dataset.originalHtml) {
                button.innerHTML = button.dataset.originalHtml;
                delete button.dataset.originalHtml;
                delete button.dataset.wasDisabled;
            }
        }
    }

    var SKELETON_WIDTHS = [46, 72, 58, 84, 63, 51, 76, 44, 68, 56, 80, 49];

    function skeletonRows(tbody, cols, rows) {
        if (!tbody) {
            return;
        }
        var html = [];
        for (var r = 0; r < (rows || 4); r++) {
            html.push('<tr class="sk-table">');
            for (var c = 0; c < cols; c++) {
                var width = SKELETON_WIDTHS[(r * cols + c) % SKELETON_WIDTHS.length];
                html.push('<td><span class="skeleton" style="width:' + width + '%"></span></td>');
            }
            html.push('</tr>');
        }
        tbody.innerHTML = html.join('');
    }

    function emptyRow(tbody, cols, title, desc) {
        if (!tbody) {
            return;
        }
        tbody.innerHTML = '<tr><td colspan="' + cols + '" class="empty">'
            + '<div class="empty-title">' + esc(title || '暂无数据') + '</div>'
            + (desc ? '<div class="empty-desc">' + esc(desc) + '</div>' : '')
            + '</td></tr>';
    }

    /* ---------------- 进度与条形 ---------------- */

    function setProgress(fill, percent) {
        if (!fill) {
            return;
        }
        var value = Math.max(0, Math.min(100, Number(percent) || 0));
        requestAnimationFrame(function () {
            fill.style.width = value + '%';
        });
    }

    // 把 [data-fill="42"] 从 0 过渡到目标宽度，避免首帧就就位而不产生动画
    function animateFills(root) {
        (root || document).querySelectorAll('[data-fill]').forEach(function (el) {
            var value = Math.max(0, Math.min(100, Number(el.getAttribute('data-fill')) || 0));
            el.style.width = '0%';
            requestAnimationFrame(function () {
                requestAnimationFrame(function () {
                    el.style.width = value + '%';
                });
            });
        });
    }

    /* ---------------- 其他工具 ---------------- */

    function qs(name) {
        return new URLSearchParams(location.search).get(name);
    }

    function money(value, digits) {
        if (value === null || value === undefined || value === '') {
            return '-';
        }
        return Number(value).toFixed(digits === undefined ? 1 : digits);
    }

    function percent(value) {
        if (value === null || value === undefined || value === '') {
            return '-';
        }
        return Number(value).toFixed(2) + '%';
    }

    function statusBadge(status) {
        if (status === 'SUBMITTED') {
            return '<span class="badge badge-pass">已提交</span>';
        }
        if (status === 'DRAFT') {
            return '<span class="badge badge-draft">草稿</span>';
        }
        return '<span class="badge badge-empty">未录入</span>';
    }

    function timeNow() {
        var now = new Date();
        function pad(n) {
            return n < 10 ? '0' + n : '' + n;
        }
        return pad(now.getHours()) + ':' + pad(now.getMinutes()) + ':' + pad(now.getSeconds());
    }

    function debounce(fn, wait) {
        var timer = null;
        return function () {
            var args = arguments;
            var self = this;
            clearTimeout(timer);
            timer = setTimeout(function () {
                fn.apply(self, args);
            }, wait === undefined ? 300 : wait);
        };
    }

    function activeNav() {
        var path = location.pathname;
        document.querySelectorAll('.nav a').forEach(function (link) {
            var href = link.getAttribute('href');
            if (href === path || (href !== '/' && path.indexOf(href) === 0)) {
                link.classList.add('active');
            }
        });
    }

    function initTopbar() {
        var topbar = document.querySelector('.topbar');
        if (topbar) {
            var onScroll = function () {
                topbar.classList.toggle('is-scrolled', window.scrollY > 4);
            };
            window.addEventListener('scroll', onScroll, { passive: true });
            onScroll();
        }

        var button = document.getElementById('logoutBtn');
        if (!button) {
            return;
        }
        var leaving = false;

        function goLogin() {
            if (leaving) {
                return;
            }
            leaving = true;
            location.replace('/login');
        }

        button.addEventListener('click', async function () {
            if (leaving) {
                return;
            }
            setBusy(button, true, '退出中…');
            // 网络卡住时也要保证离开，不能让按钮看起来“点了没反应”
            setTimeout(goLogin, 1200);
            try {
                await fetch('/api/auth/logout', { method: 'POST' });
            } catch (e) {
                // 忽略登出异常，直接回登录页
            }
            goLogin();
        });
    }

    function fillSelect(select, items, valueKey, labelKey, selected) {
        select.innerHTML = items.map(function (item) {
            var selectedAttr = String(item[valueKey]) === String(selected) ? ' selected' : '';
            return '<option value="' + item[valueKey] + '"' + selectedAttr + '>' + esc(item[labelKey]) + '</option>';
        }).join('');
    }

    function start() {
        activeNav();
        initTopbar();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', start);
    } else {
        start();
    }

    return {
        api: api,
        toast: toast,
        confirm: confirmDialog,
        setBusy: setBusy,
        skeletonRows: skeletonRows,
        emptyRow: emptyRow,
        setProgress: setProgress,
        animateFills: animateFills,
        qs: qs,
        esc: esc,
        money: money,
        percent: percent,
        timeNow: timeNow,
        debounce: debounce,
        statusBadge: statusBadge,
        fillSelect: fillSelect
    };
})();
