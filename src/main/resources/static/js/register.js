
document.getElementById('registerForm').addEventListener('submit', function(event) {

    event.preventDefault();

    const errorFields = document.querySelectorAll('.error-message');

    errorFields.forEach(function(element) {
        element.innerText = '';
    });

    const userData = {
        userNume: document.getElementById('nume').value,
        userPrenume: document.getElementById('prenume').value,
        userEmail: document.getElementById('email').value,
        userParola: document.getElementById('parola').value,
    };


    fetch('http://localhost:8080/api/users/register', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(userData)
    })
        .then(async response => {
            if (response.ok) {
                const userLogat = await response.json();
                sessionStorage.setItem('userCurent', JSON.stringify(userLogat));
                window.location.href = "Main.html";
                document.getElementById('registerForm').reset();
            } else {
                const errorsMap = await response.json();

                for (const [key, message] of Object.entries(errorsMap)) {
                    const errorElementId = "error-" + key;
                    const errorElement = document.getElementById(errorElementId);

                    if (errorElement) {
                        errorElement.innerText = message;
                    }
                }
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert("Eroare de conexiune cu serverul.");
        });
});