// SBPK_shop 主JavaScript文件

// 矩阵雨背景效果
function initMatrixRain() {
    const canvas = document.getElementById('matrixCanvas');
    if (!canvas) return;

    const ctx = canvas.getContext('2d');

    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;

    const matrix = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123456789@#$%^&*()*&^%+-/~{[|`]}";
    const matrixArray = matrix.split("");

    const fontSize = 10;
    const columns = canvas.width / fontSize;

    const drops = [];
    for(let x = 0; x < columns; x++) {
        drops[x] = 1;
    }

    function draw() {
        ctx.fillStyle = 'rgba(10, 10, 26, 0.04)';
        ctx.fillRect(0, 0, canvas.width, canvas.height);

        ctx.fillStyle = '#00f0ff';
        ctx.font = fontSize + 'px monospace';

        for(let i = 0; i < drops.length; i++) {
            const text = matrixArray[Math.floor(Math.random() * matrixArray.length)];
            ctx.fillText(text, i * fontSize, drops[i] * fontSize);

            if(drops[i] * fontSize > canvas.height && Math.random() > 0.975) {
                drops[i] = 0;
            }
            drops[i]++;
        }
    }

    setInterval(draw, 35);

    // 响应窗口大小变化
    window.addEventListener('resize', () => {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
    });
}

// 加载热门商品
async function loadHotProducts() {
    try {
        const response = await fetch('/api/product/hot');
        if (response.ok) {
            const result = await response.json();
            if (result.code === 200) {
                displayProducts(result.data, 'hotProducts');
            }
        }
    } catch (error) {
        console.error('Failed to load hot products:', error);
    }
}

// 显示商品
function displayProducts(products, containerId) {
    const container = document.getElementById(containerId);
    if (!container) return;

    container.innerHTML = products.map(product => `
        <div class="col-md-4 mb-4">
            <div class="product-card h-100">
                <div class="product-image">
                    <img src="${product.mainImage || '/images/product-default.jpg'}"
                         class="img-fluid" alt="${product.name}">
                    ${product.isHot ? '<span class="product-badge">热销</span>' : ''}
                    ${product.isNew ? '<span class="product-badge">新品</span>' : ''}
                </div>
                <div class="card-body">
                    <h5 class="product-name">${product.name}</h5>
                    <p class="text-secondary small">${product.description}</p>
                    <div class="d-flex justify-content-between align-items-center mt-3">
                        <div>
                            <span class="product-price">¥${product.price}</span>
                            ${product.originalPrice > 0 ?
                                `<span class="product-original-price">¥${product.originalPrice}</span>` : ''}
                        </div>
                        <button class="cyber-btn" onclick="addToCart(${product.id})">
                            <i class="fas fa-shopping-cart"></i>
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `).join('');
}

// 添加到购物车
function addToCart(productId) {
    // 这里添加购物车逻辑
    console.log('Add to cart:', productId);
    // 显示成功提示
    showNotification('已添加到购物车', 'success');
}

// 显示通知
function showNotification(message, type = 'info') {
    const notification = document.createElement('div');
    notification.className = `alert alert-${type} position-fixed top-0 end-0 m-3`;
    notification.style.zIndex = '9999';
    notification.innerHTML = `
        ${message}
        <button type="button" class="btn-close" onclick="this.parentElement.remove()"></button>
    `;
    document.body.appendChild(notification);

    // 3秒后自动移除
    setTimeout(() => {
        notification.remove();
    }, 3000);
}

// 初始化
document.addEventListener('DOMContentLoaded', function() {
    // 初始化矩阵雨效果
    initMatrixRain();

    // 加载热门商品
    loadHotProducts();

    // 添加滚动效果
    window.addEventListener('scroll', function() {
        const navbar = document.querySelector('.navbar');
        if (window.scrollY > 50) {
            navbar.style.backgroundColor = 'rgba(10, 10, 26, 0.95)';
        } else {
            navbar.style.backgroundColor = 'rgba(26, 26, 46, 0.9)';
        }
    });
});

// 节流函数
function throttle(func, delay) {
    let timeoutId;
    let lastExecTime = 0;

    return function(...args) {
        const currentTime = Date.now();

        if (currentTime - lastExecTime > delay) {
            func.apply(this, args);
            lastExecTime = currentTime;
        } else {
            clearTimeout(timeoutId);
            timeoutId = setTimeout(() => {
                func.apply(this, args);
                lastExecTime = Date.now();
            }, delay - (currentTime - lastExecTime));
        }
    };
}

// 防抖函数
function debounce(func, delay) {
    let timeoutId;

    return function(...args) {
        clearTimeout(timeoutId);
        timeoutId = setTimeout(() => {
            func.apply(this, args);
        }, delay);
    };
}