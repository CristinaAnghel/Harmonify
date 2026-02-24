document.addEventListener('DOMContentLoaded', function() {
    const userString = sessionStorage.getItem('userCurent');
    if (userString) {
        const user = JSON.parse(userString);

        document.getElementById('nume-user').innerText = user.userUsername || (user.userPrenume + " " + user.userNume);

        const avatarImg = document.getElementById('avatar-user');
        if (user.userAvatarUrl && user.userAvatarUrl.trim() !== "") {
            avatarImg.src = user.userAvatarUrl;
        }

        longestPlaylist(user.userID);
        mostListenedPlaylist(user.userID);
        mostListenedSong(user.userID);
        mostListenedArtist(user.userID);
        mostListenedAlbum(user.userID);
        mostCommonSong(user.userID);
        mostCommonArtist(user.userID);

    } else {
        window.location.href = "login.html";
    }
});

function logout() {
    sessionStorage.removeItem('userCurent');
    window.location.href = "login.html";
}


function longestPlaylist(userId){
    const name = document.getElementById('longestName');
    const durata = document.getElementById('longestDurata');
    const error = document.getElementById('error-longest');

    fetch(`http://localhost:8080/api/playlists/longest?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.playlistNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    const playlist = data[0];
                    durata.innerText = playlist.durataInOre;

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                durata.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au găsit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostListenedPlaylist(userId){
    const name = document.getElementById('mostPlaylistName');
    const error = document.getElementById('error-mostPlaylist');

    fetch(`http://localhost:8080/api/playlists/most-listened?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.playlistNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au găsit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostListenedSong(userId){
    const name = document.getElementById('mostSongName');
    const error = document.getElementById('error-mostSongs');

    fetch(`http://localhost:8080/api/melodii/most-listened?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.melodieNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au găsit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostListenedArtist(userId){
    const name = document.getElementById('mostArtistName');
    const error = document.getElementById('error-mostArtist');

    fetch(`http://localhost:8080/api/artists/most-listened?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.artistNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au găsit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostListenedAlbum(userId){
    const name = document.getElementById('mostAlbumName');
    const error = document.getElementById('error-mostAlbum');

    fetch(`http://localhost:8080/api/albums/most-listened?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.albumNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au găsit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostCommonSong(userId){
    const name = document.getElementById('mostCommonSong');
    const error = document.getElementById('error-commonSong');

    fetch(`http://localhost:8080/api/playlists/most-commonSong?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.melodieNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au gasit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}


function mostCommonArtist(userId){
    const name = document.getElementById('mostCommonArtist');
    const error = document.getElementById('error-commonArtist');

    fetch(`http://localhost:8080/api/playlists/most-commonArtist?userId=${userId}`)
        .then(async response => {
            if (response.ok) {
                const data = await response.json();

                if (data.length > 0) {
                    const toateNumele = data.map(p => p.artistNume).join('\n');

                    name.innerText = toateNumele;

                    name.style.whiteSpace = "pre-line";
                    name.style.lineHeight = "1.5";

                    error.innerText = "";
                }
            } else {
                const errData = await response.json();
                name.innerText = "-";
                if (errData.wrappedError) {
                    error.innerText = errData.wrappedError;
                } else {
                    error.innerText = "Nu s-au gasit date.";
                }
            }
        })
        .catch(err => {
            console.error(err);
            error.innerText = "Eroare de conexiune.";
        });
}
