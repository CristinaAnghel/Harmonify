let globalSongsList = [];
let songIdToDelete = null;
let songIdToModify = null;


document.addEventListener('DOMContentLoaded', function() {
    const userString = sessionStorage.getItem('userCurent');
    if (userString) {
        const user = JSON.parse(userString);
        document.getElementById('nume-user').innerText = user.userUsername || (user.userPrenume + " " + user.userNume);
        const avatarImg = document.getElementById('avatar-user');
        avatarImg.src = (user.userAvatarUrl && user.userAvatarUrl.trim() !== "")
            ? user.userAvatarUrl
            : "https://cdn-icons-png.flaticon.com/512/1077/1077114.png";
    } else {
        window.location.href = "login.html";
    }

    loadSongs();
});


function loadSongs() {
    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch('http://localhost:8080/api/melodii/allUser?userId=' + user.userID)
        .then(response => response.json())
        .then(data => {
            globalSongsList = data;

            renderGrid(globalSongsList);
        })
        .catch(err => console.error("Eroare incarcare melodii:", err));
}


function sortSongs(order) {
    if (order === 'asc') {
        globalSongsList.sort((a, b) => {
            const numeA = (a.melodieNume || "").toLowerCase();
            const numeB = (b.melodieNume || "").toLowerCase();
            return numeA.localeCompare(numeB);
        });
    } else if (order === 'desc') {
        globalSongsList.sort((a, b) => {
            const numeA = (a.melodieNume || "").toLowerCase();
            const numeB = (b.melodieNume || "").toLowerCase();
            return numeB.localeCompare(numeA);
        });
    }

    renderGrid(globalSongsList);
}


function renderGrid(songsList) {
    const grid = document.getElementById('songs-grid');
    grid.innerHTML = '';


    const addCard = document.createElement('div');
    addCard.className = 'songs-card add-card';
    addCard.onclick = function() { openModal(); };
    addCard.innerHTML = `<div class="add-icon">+</div><div class="add-text">Add Song</div>`;
    grid.appendChild(addCard);


    songsList.forEach(song => {
        const card = document.createElement('div');
        card.className = 'songs-card';

        const nume = song.melodieNume || 'Unknown';
        const numeArtist = song.numeArtist || 'Unknown';
        const durata = song.durataInMinute || 'Unknown';
        const gen = song.melodieGen || '';
        const albumName = '';

        card.innerHTML = `
            <button class="delete-btn" onclick="deleteSongs(${song.melodieId}, '${nume.replace(/'/g, "\\'")}', event)">✕</button>
           
            <h3 class="songs-name">${nume}</h3>
            <p class = "songs-artist-name">${numeArtist}</p>
            <p class = "songs-durata">${durata}</p>
            <button class = "listen-btn" onclick = "listenToSong(${song.melodieId})">Listen</button>
            <button class="modif-btn" onclick="modifySongs(${song.melodieId})">Modify Song</button>
            <button class="view-btn" onclick="viewDetails(${song.melodieId}, '${nume}')">View Details</button>
        `;
        grid.appendChild(card);
    });
}


function listenToSong(id) {
    const song = globalSongsList.find(s => s.melodieId === id);

    if (!song) {
        console.error("Nu am gasit melodia cu id:", id);
        return;
    }

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/melodii/listen/${id}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        }
    }).then(async response => {
        if (response.ok) {
            alert("Ai ascultat!");
            loadSongs();
        }
    }).catch(error => {
        console.error('Error:', error);
        alert("Eroare de conexiune.");
    });
}


function modifySongs(id) {
    songIdToModify = id;

    const song = globalSongsList.find(s => s.melodieId === id);

    if (!song) {
        console.error("Nu am gasit melodia cu id:", id);
        return;
    }

    const numeSong = song.melodieNume || "";
    const genVechi = song.melodieGen || "";
    const durataVeche = song.melodieDurata || "";
    const albumVechi = song.numeAlbum || "";

    document.getElementById('modifySongsName').innerText = "Modify: " + numeSong;

    document.getElementById('oldSongsName').value = numeSong;
    document.getElementById('oldSongsGen').value = genVechi;
    document.getElementById('oldSongsDurata').value = durataVeche;
    document.getElementById('oldSongsAlbum').value = albumVechi;

    openModalModify();
}


document.getElementById('modifySongsForm').addEventListener('submit', function(e) {
    e.preventDefault();

    if (!songIdToModify) return;

    const nume = document.getElementById('oldSongsName').value;
    const album = document.getElementById('oldSongsAlbum').value;
    const gen = document.getElementById('oldSongsGen').value;
    const durata = document.getElementById('oldSongsDurata').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    document.querySelectorAll('.error-message').forEach(el => el.innerText = "");

    fetch(`http://localhost:8080/api/melodii/update/${songIdToModify}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            melodieNume : nume,
            melodieAlbum: album,
            melodieGen: gen,
            melodieDurata: durata
        })
    })
        .then(async response => {
            if (response.ok) {
                closeModalModify();
                loadSongs();
            } else {
                const errorsMap = await response.json();
                if (typeof errorsMap === 'string') {
                    alert("Eroare: " + errorsMap);
                } else {
                    for (const [key, message] of Object.entries(errorsMap)) {
                        const errorElementId = "errorModif-" + key;
                        const errorElement = document.getElementById(errorElementId);
                        if (errorElement) {
                            errorElement.innerText = message;
                        }
                    }
                }
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert("Eroare de conexiune.");
        });
});


function deleteSongs(songId, songName, event) {
    if (event) event.stopPropagation();

    songIdToDelete = songId;

    document.getElementById('deleteSongsName').innerText = songName || "Cantec necunoscut";

    document.getElementById('deleteSongsModal').style.display = 'block';
}


function confirmDeleteAction() {
    if (!songIdToDelete) return;

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);


    fetch(`http://localhost:8080/api/melodii/delete/${songIdToDelete}?userId=${user.userID}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (response.ok) {
                console.log("Cantec sters cu succes:", songIdToDelete);

                closeDeleteModal();

                loadSongs();
            } else {
                alert("Nu s-a putut sterge melodia. Verifica consola.");
                console.error("Eroare la stergere, status:", response.status);
            }
        })
        .catch(err => {
            console.error("Eroare retea:", err);
            alert("Eroare de conexiune la server.");
        });
}

function closeDeleteModal() {
    document.getElementById('deleteSongsModal').style.display = 'none';
    songIdToDelete = null;
}


function viewDetails(id, numeSong) {
    document.getElementById('viewSongsName').innerText = numeSong;

    openModalView();

    const playlistsList = document.getElementById('viewSongsPlaylistList');
    const albumsList = document.getElementById('viewSongsAlbumList');

    playlistsList.innerHTML = '<li>Loading songs...</li>';
    albumsList.innerHTML = '<li>Loading albums...</li>';

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) {
        console.error("Nu esti logat!");
        return;
    }
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/playlists/playlistWithSong/${id}?userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            playlistsList.innerHTML = '';

            if (data.length === 0) {
                playlistsList.innerHTML = '<li>Nu ai adaugat aceasta melodie in vreun playlist.</li>';
            } else {
                data.forEach(playlist => {
                    playlistsList.innerHTML += `<li>${playlist.playlistNume || playlist.nume}</li>`;
                });
            }
        })
        .catch(err => {
            console.error(err);
            playlistsList.innerHTML = '<li>Eroare la incarcare.</li>';
        });


    fetch(`http://localhost:8080/api/albums/albumWithSong/${id}?userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            albumsList.innerHTML = '';

            if (data.length === 0) {
                albumsList.innerHTML = '<li>Acest cantec nu apartine vreunui album</li>';
            } else {
                data.forEach(album => {
                    albumsList.innerHTML += `<li>${album.albumNume || album.nume}</li>`;
                });
            }
        })
        .catch(err => {
            console.error(err);
            albumsList.innerHTML = '<li>Eroare la incarcare.</li>';
        });

}


function searchSongs() {
    const input = document.getElementById('searchInput');
    const filter = input.value.toUpperCase();
    const grid = document.getElementById('songs-grid');
    const cards = grid.getElementsByClassName('songs-card');


    for (let i = 1; i < cards.length; i++) {
        const nameTag = cards[i].getElementsByClassName("songs-name")[0];
        if (nameTag) {
            const txtValue = nameTag.textContent || nameTag.innerText;
            if (txtValue.toUpperCase().indexOf(filter) > -1) {
                cards[i].style.display = "";
            } else {
                cards[i].style.display = "none";
            }
        }
    }
}


function logout() {
    sessionStorage.removeItem('userCurent');
    window.location.href = "login.html";
}


function openModal() {
    document.getElementById('addSongsModal').style.display = 'block';
}

function closeModal() {
    document.getElementById('addSongsModal').style.display = 'none';

    document.getElementById('addSongsForm').reset();

    const errorMessages = document.querySelectorAll('.error-message');

    errorMessages.forEach(function(element) {
        element.innerText = "";
    });
}


window.onclick = function(event) {
    const addModal = document.getElementById('addSongsModal');
    const viewModal = document.getElementById('viewSongsModal');
    const modifModal = document.getElementById('modifySongsModal');

    if (event.target == addModal) {
        closeModal();
    }

    if (event.target == viewModal) {
        closeModalView();
    }

    if(event.target == modifModal) {
        closeModalModify();
    }
}


document.getElementById('addSongsForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const name = document.getElementById('newSongsName').value;
    const artist = document.getElementById('newSongsArtist').value;
    const album = document.getElementById('newSongsAlbum').value;
    const gen = document.getElementById('newSongsGen').value;
    const durata = document.getElementById('newSongsDurata').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    fetch('http://localhost:8080/api/melodii/add-melodie?userId=' + user.userID, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            melodieNume: name,
            melodieArtist : artist,
            melodieGen : gen,
            melodieAlbum : album,
            melodieDurata : durata,
        })
    })
        .then(async response =>{
            if(response.ok){
                document.getElementById('addSongsForm').reset();
                closeModal();
                loadSongs();
            }else{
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


function openModalView() {
    document.getElementById('viewSongsModal').style.display = 'block';
}

function closeModalView() {
    document.getElementById('viewSongsModal').style.display = 'none';
    document.getElementById('viewSongsForm').reset();

}


function openModalModify() {
    document.getElementById('modifySongsModal').style.display = 'block';
}

function closeModalModify() {
    document.getElementById('modifySongsModal').style.display = 'none';
    document.getElementById('modifySongsForm').reset();

    const errorIds = [
        'errorModif-melodieNume',
        'errorModif-melodieGen',
        'errorModif-melodieDurata',
        'errorModif-melodieAlbum'
    ];

    errorIds.forEach(id => {
        const element = document.getElementById(id);
        if (element) {
            element.innerText = "";
        }
    });

}
