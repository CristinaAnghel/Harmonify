let globalPlaylistsList = [];
let playlistIdToDelete = null;
let playlistIdToModify = null;
let currentViewedPlaylistId = null;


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

    loadPlaylists();
});


function loadPlaylists() {
    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch('http://localhost:8080/api/playlists/allUser?userId=' + user.userID)
        .then(response => response.json())
        .then(data => {
            globalPlaylistsList = data;

            renderGrid(globalPlaylistsList);
        })
        .catch(err => console.error("Eroare incarcare playlisturi:", err));
}


function sortPlaylists(order) {
    if (order === 'asc') {
        globalPlaylistsList.sort((a, b) => {
            const numeA = (a.playlistNume || "").toLowerCase();
            const numeB = (b.playlistNume || "").toLowerCase();
            return numeA.localeCompare(numeB);
        });
    } else if (order === 'desc') {
        globalSongsList.sort((a, b) => {
            const numeA = (a.playlistNume || "").toLowerCase();
            const numeB = (b.playlistNume || "").toLowerCase();
            return numeB.localeCompare(numeA);
        });
    }

    renderGrid(globalPlaylistsList);
}


function renderGrid(playlistsList) {
    const grid = document.getElementById('playlists-grid');
    grid.innerHTML = '';


    const addCard = document.createElement('div');
    addCard.className = 'playlists-card add-card';
    addCard.onclick = function() { openModal(); };
    addCard.innerHTML = `<div class="add-icon">+</div><div class="add-text">Add Playlist</div>`;
    grid.appendChild(addCard);


    playlistsList.forEach(playlist => {
        const card = document.createElement('div');
        card.className = 'playlists-card';

        const nume = playlist.playlistNume || 'Unknown';
        const descriere = playlist.playlistDescriere || '';
        const durata = playlist.durataInOre || '';

        card.innerHTML = `
            <button class="delete-btn" onclick="deletePlaylists(${playlist.playlistId}, '${nume.replace(/'/g, "\\'")}', event)">✕</button>
           
            <h3 class="playlists-name">${nume}</h3>
            <p class = "playlists-description">${descriere}</p>
            <p class = "playlists-durata">${durata}</p>
            <button class = "listen-btn" onclick = "listenToPlaylist(${playlist.playlistId})">Listen</button>
            <button class="modif-btn" onclick="modifyPlaylists(${playlist.playlistId})">Modify Playlist</button>
            <button class="view-btn" onclick="viewDetails(${playlist.playlistId}, '${nume}')">Songs</button>
        `;
        grid.appendChild(card);
    });
}


function listenToPlaylist(id) {
    const playlist = globalPlaylistsList.find(s => s.playlistId === id);

    if (!playlist) {
        return;
    }

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/playlists/listen/${id}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        }
    }).then(async response => {
        if (response.ok) {
            alert("Ai ascultat!");
            loadPlaylists();
        }
    }).catch(error => {
        console.error('Error:', error);
        alert("Eroare de conexiune.");
    });
}


function modifyPlaylists(id) {
    playlistIdToModify = id;

    const playlist = globalPlaylistsList.find(s => s.playlistId === id);

    if (!playlist) {
        return;
    }

    const numePlaylist = playlist.playlistNume || "";
    const decsriereVeche = playlist.playlistDescriere || "";

    document.getElementById('modifyPlaylistsName').innerText = "Modify: " + numePlaylist;

    document.getElementById('oldPlaylistsName').value = numePlaylist;
    document.getElementById('oldPlaylistsDescription').value = decsriereVeche;

    openModalModify();
}


document.getElementById('modifyPlaylistsForm').addEventListener('submit', function(e) {
    e.preventDefault();

    if (!playlistIdToModify) return;

    const name = document.getElementById('oldPlaylistsName').value;
    const descriere = document.getElementById('oldPlaylistsDescription').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    document.querySelectorAll('.error-message').forEach(el => el.innerText = "");

    fetch(`http://localhost:8080/api/playlists/update/${playlistIdToModify}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            playlistNume : name,
            playlistDescriere: descriere,
        })
    })
        .then(async response => {
            if (response.ok) {
                closeModalModify();
                loadPlaylists();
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


function deletePlaylists(playlistId, playlistName, event) {
    if (event) event.stopPropagation();

    playlistIdToDelete = playlistId;

    document.getElementById('deletePlaylistsName').innerText = playlistName || "Playlist necunoscut";

    document.getElementById('deletePlaylistsModal').style.display = 'block';
}


function confirmDeleteAction() {
    if (!playlistIdToDelete) return;

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);


    fetch(`http://localhost:8080/api/playlists/delete/${playlistIdToDelete}?userId=${user.userID}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (response.ok) {
                closeDeleteModal();

                loadPlaylists();
            } else {
                alert("Nu s-a putut sterge playlistul. Verifica consola.");
                console.error("Eroare la stergere, status:", response.status);
            }
        })
        .catch(err => {
            console.error("Eroare retea:", err);
            alert("Eroare de conexiune la server.");
        });
}


function closeDeleteModal() {
    document.getElementById('deletePlaylistsModal').style.display = 'none';
    playlistIdToDelete = null;
}


function viewDetails(id, numePlaylist) {
    document.getElementById('viewPlaylistsName').innerText = numePlaylist;

    currentViewedPlaylistId = id;

    openModalView();

    const songsList = document.getElementById('viewPlaylistsSongsList');

    songsList.innerHTML = '<li>Loading songs...</li>';

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) {
        console.error("Nu esti logat!");
        return;
    }
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/melodii/melodiiInPlaylist/${id}?userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            songsList.innerHTML = '';

            if (data.length === 0) {
                songsList.innerHTML = '<li>Nu ai adaugat melodii in acest playlist</li>';
            } else {
                data.forEach(song => {
                    songsList.innerHTML += `
                        <li>
                            <span class="song-text">${song.melodieNume || song.nume}</span>
                            <button class="remove-song-btn" onclick="removeSongFromPlaylist(${id}, ${song.melodieId})">✕</button>
                        </li>`;
                });
            }
        })
        .catch(err => {
            console.error(err);
            songsList.innerHTML = '<li>Eroare la incarcare.</li>';
        });
}


function removeSongFromPlaylist(playlistId, songId) {
    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    fetch(`http://localhost:8080/api/playlists/removeSong?playlistId=${playlistId}&melodieId=${songId}&userId=${user.userID}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (response.ok) {
                const numePlaylist = document.getElementById('viewPlaylistsName').innerText;
                viewDetails(playlistId, numePlaylist);
            } else {
                alert("Eroare la ștergerea melodiei.");
            }
        })
        .catch(err => console.error(err));
}



function searchPlaylists() {
    const input = document.getElementById('searchInput');
    const filter = input.value.toUpperCase();
    const grid = document.getElementById('playlists-grid');
    const cards = grid.getElementsByClassName('playlists-card');


    for (let i = 1; i < cards.length; i++) {
        const nameTag = cards[i].getElementsByClassName("playlists-name")[0];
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
    document.getElementById('addPlaylistsModal').style.display = 'block';
}


function closeModal() {
    document.getElementById('addPlaylistsModal').style.display = 'none';

    document.getElementById('addPlaylistsForm').reset();

    const errorMessages = document.querySelectorAll('.error-message');

    errorMessages.forEach(function(element) {
        element.innerText = "";
    });
}


window.onclick = function(event) {
    const addModal = document.getElementById('addPlaylistsModal');
    const viewModal = document.getElementById('viewPlaylistsModal');
    const modifModal = document.getElementById('modifyPlaylistsModal');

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


document.getElementById('addPlaylistsForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const name = document.getElementById('newPlaylistsName').value;
    const descriere = document.getElementById('newPlaylistsDescription').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    fetch('http://localhost:8080/api/playlists/add-playlist?userId=' + user.userID, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            playlistNume: name,
            playlistDescriere: descriere
        })
    })
        .then(async response =>{
            if(response.ok){
                document.getElementById('addPlaylistsForm').reset();
                closeModal();
                loadPlaylists();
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
    document.getElementById('viewPlaylistsModal').style.display = 'block';
}

function closeModalView() {
    document.getElementById('viewPlaylistsModal').style.display = 'none';
}


function openModalModify() {
    document.getElementById('modifyPlaylistsModal').style.display = 'block';
}

function closeModalModify() {
    document.getElementById('modifyPlaylistsModal').style.display = 'none';
    document.getElementById('modifyPlaylistsForm').reset();

}


function addSongToPlaylist(){
    openSongsModal();
}

function openSongsModal() {
    document.getElementById('addSongsModal').style.display = 'block';
}

function closeSongsModal() {
    document.getElementById('addSongsModal').style.display = 'none';
    document.getElementById('addSongsForm').reset();

    const errorMessages = document.querySelectorAll('#addSongsModal .error-message');

    errorMessages.forEach(function(element) {
        element.innerText = "";
    });

}


document.getElementById('addSongsForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const name = document.getElementById('newSongsName').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    fetch(`http://localhost:8080/api/melodiiplaylist/add-song-playlist?melodieNume=${encodeURIComponent(name)}&playlistId=${currentViewedPlaylistId}&userId=${user.userID}`, {
        method: 'POST'
    })
        .then(async response =>{
            if(response.ok){
                closeSongsModal();
                const playlistName = document.getElementById('viewPlaylistsName').innerText;
                viewDetails(currentViewedPlaylistId, playlistName);
                loadPlaylists();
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
