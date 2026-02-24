document.addEventListener('DOMContentLoaded', function() {
    const userString = sessionStorage.getItem('userCurent');
    if (userString) {
        const user = JSON.parse(userString);

        document.getElementById('nume-user').innerText = user.userUsername || (user.userPrenume + " " + user.userNume);

        const avatarImg = document.getElementById('avatar-user');
        if (user.userAvatarUrl && user.userAvatarUrl.trim() !== "") {
            avatarImg.src = user.userAvatarUrl;
        }
    } else {
        window.location.href = "login.html";
    }
});

function logout() {
    sessionStorage.removeItem('userCurent');
    window.location.href = "login.html";
}