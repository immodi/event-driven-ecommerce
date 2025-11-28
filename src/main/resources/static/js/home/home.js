      document.addEventListener('DOMContentLoaded', function() {
            // Add to cart functionality
            document.body.addEventListener('click', function(e) {
                if (e.target.classList.contains('add-to-cart') || e.target.closest('.add-to-cart')) {
                    const button = e.target.classList.contains('add-to-cart') ? e.target : e.target.closest('.add-to-cart');
                    const productId = button.getAttribute('data-product-id');
                    const productName = button.closest('.product-card').querySelector('.product-name').textContent;

                    // Visual feedback
                    const originalText = button.innerHTML;
                    button.innerHTML = '<i class="fas fa-check"></i> Added!';
                    button.classList.add('bg-green-600');
                    button.classList.remove('bg-indigo-600', 'hover:bg-indigo-700');

                    setTimeout(() => {
                        button.innerHTML = originalText;
                        button.classList.remove('bg-green-600');
                        button.classList.add('bg-indigo-600', 'hover:bg-indigo-700');
                    }, 2000);

                    console.log(`Added product ${productId}: ${productName} to cart`);
                }

                // Wishlist functionality
                if (e.target.classList.contains('wishlist-btn') || e.target.closest('.wishlist-btn')) {
                    const button = e.target.classList.contains('wishlist-btn') ? e.target : e.target.closest('.wishlist-btn');
                    const icon = button.querySelector('i');

                    button.classList.toggle('text-red-500');
                    button.classList.toggle('text-gray-400');

                    if (button.classList.contains('text-red-500')) {
                        icon.classList.remove('far');
                        icon.classList.add('fas');
                    } else {
                        icon.classList.remove('fas');
                        icon.classList.add('far');
                    }
                }
            });
        });