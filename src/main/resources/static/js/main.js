 document.addEventListener('DOMContentLoaded', function() {
    const buttons = document.querySelectorAll('button');
    buttons.forEach(button => {
        button.addEventListener('click', function() {
            this.classList.add('transform', 'scale-95');
            setTimeout(() => {
                this.classList.remove('transform', 'scale-95');
            }, 150);
        });
    });
});