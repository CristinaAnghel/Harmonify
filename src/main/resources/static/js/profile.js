document.addEventListener('DOMContentLoaded', function() {
    const userString = sessionStorage.getItem('userCurent');

    if (!userString) {
        window.location.href = "login.html";
        return;
    }

    const user = JSON.parse(userString);

    const displayText = (user.userUsername && user.userUsername.trim() !== "")
        ? user.userUsername
        : (user.userPrenume + " " + user.userNume);

    if(document.getElementById('nume-user')) {
        document.getElementById('nume-user').innerText = displayText;
    }

    const avatarImg = document.getElementById('avatar-user');
    if(avatarImg) {
        if(user.userAvatarUrl && user.userAvatarUrl.trim() !== "") {
            avatarImg.src = user.userAvatarUrl;
        } else {
            avatarImg.src = "https://cdn-icons-png.flaticon.com/512/1077/1077114.png";
        }
    }


    if(document.getElementById('email')) {
        document.getElementById('email').value = user.userEmail || '';
        document.getElementById('nume').value = user.userNume || '';
        document.getElementById('prenume').value = user.userPrenume || '';

        document.getElementById('username').value = user.userUsername || '';

        document.getElementById('avatar').value = user.userAvatarUrl || '';
    }


    const profileForm = document.getElementById('profileForm');

    if(profileForm) {
        profileForm.addEventListener('submit', function(event) {
            event.preventDefault();

            const inputUsername = document.getElementById('username').value;
            const inputAvatar = document.getElementById('avatar').value;

            const updatedData = {
                userID: user.userID,

                userUsername: inputUsername,
                userAvatarUrl: inputAvatar,

                userEmail: user.userEmail,
                userNume: user.userNume,
                userPrenume: user.userPrenume,
                userParola: user.userParola,
                userDataCrearii: user.userDataCrearii
            };

            fetch('http://localhost:8080/api/users/update', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(updatedData)
            })
                .then(async response => {
                    if (response.ok) {
                        const newUser = await response.json();

                        sessionStorage.setItem('userCurent', JSON.stringify(newUser));

                        location.reload();
                    } else {
                        alert("Eroare la actualizare.");
                    }
                })
                .catch(err => console.error(err));
        });
    }
});

function logout() {
    sessionStorage.removeItem('userCurent');
    window.location.href = "login.html";
}

