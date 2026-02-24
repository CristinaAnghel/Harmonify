let globalAlbumsList = [];
let albumIdToDelete = null;
let albumIdToModify = null;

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

    loadAlbums();
});


function loadAlbums() {
    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch('http://localhost:8080/api/albums/allAlbums?userId=' + user.userID)
        .then(response => response.json())
        .then(data => {
            globalAlbumsList = data;

            renderGrid(globalAlbumsList);
        })
        .catch(err => console.error("Eroare incarcare albume:", err));
}


function sortAlbums(order) {
    if (!globalAlbumsList || globalAlbumsList.length === 0) {
        console.warn("Lista de albume e goala!");
        return;
    }

    if (order === 'asc') {
        globalAlbumsList.sort((a, b) => {
            const numeA = (a.albumNume || "").toLowerCase();
            const numeB = (b.albumNume || "").toLowerCase();
            return numeA.localeCompare(numeB);
        });
    } else if (order === 'desc') {
        globalAlbumsList.sort((a, b) => {
            const numeA = (a.albumNume || "").toLowerCase();
            const numeB = (b.albumNume || "").toLowerCase();
            return numeB.localeCompare(numeA);
        });
    }

    renderGrid(globalAlbumsList);
}


function renderGrid(albumsList) {
    const grid = document.getElementById('albums-grid');
    grid.innerHTML = '';


    const addCard = document.createElement('div');
    addCard.className = 'album-card add-card';
    addCard.onclick = function() { openModal(); };
    addCard.innerHTML = `<div class="add-icon">+</div><div class="add-text">Add Album</div>`;
    grid.appendChild(addCard);


    albumsList.forEach(album => {
        const card = document.createElement('div');
        card.className = 'album-card';

        const nume = album.albumNume || 'Unknown';
        const numeArtist = album.numeArtist || 'Unknown Artist';

        card.innerHTML = `
            <button class="delete-btn" onclick="deleteAlbum(${album.albumId}, '${nume.replace(/'/g, "\\'")}', event)">✕</button>
            
            <h3 class="album-name">${nume}</h3>
            <p class = "album-artist-name">${numeArtist}</p>
            <button class="modif-btn" onclick="modifyAlbum(${album.albumId})">Modify Album</button>
            <button class="view-btn" onclick="viewDetails(${album.albumId}, '${nume}')">View Details</button>
        `;
        grid.appendChild(card);
    });
}


function deleteAlbum(albumId, albumName, event) {
    if (event) event.stopPropagation();

    albumIdToDelete = albumId;

    document.getElementById('deleteAlbumName').innerText = albumName || "Album necunoscut";

    document.getElementById('deleteAlbumModal').style.display = 'block';
}


function confirmDeleteAction() {
    if (!albumIdToDelete) return;

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/albums/delete/${albumIdToDelete}?userId=${user.userID}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (response.ok) {
                console.log("Album sters cu succes. Melodiile au ramas.");

                closeDeleteModal();
                loadAlbums();
            } else {
                response.text().then(text => alert("Eroare: " + text));
            }
        })
        .catch(err => {
            console.error("Eroare retea:", err);
            alert("Eroare de conexiune la server.");
        });
}


function closeDeleteModal() {
    document.getElementById('deleteAlbumModal').style.display = 'none';
    albumIdToDelete = null;
}


function viewDetails(id, numeAlbum) {
    document.getElementById('viewAlbumName').innerText = numeAlbum;

    openModalView();

    const songsList = document.getElementById('viewAlbumSongsList');

    songsList.innerHTML = '<li>Loading songs...</li>';

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) {
        console.error("Nu esti logat!");
        return;
    }
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/melodii/allInAlbum?albumId=${id}&userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            songsList.innerHTML = '';

            if (data.length === 0) {
                songsList.innerHTML = '<li>Nu ai adăugat melodii pentru acest album.</li>';
            } else {
                data.forEach(song => {
                    songsList.innerHTML += `<li>${song.melodieNume || song.nume}</li>`;
                });
            }
        })
        .catch(err => {
            console.error(err);
            songsList.innerHTML = '<li>Eroare la incarcare.</li>';
        });

}


function searchAlbum() {
    const input = document.getElementById('searchInput');
    const filter = input.value.toUpperCase();
    const grid = document.getElementById('albums-grid');
    const cards = grid.getElementsByClassName('album-card');


    for (let i = 1; i < cards.length; i++) {
        const nameTag = cards[i].getElementsByClassName("album-name")[0];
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
    document.getElementById('addAlbumModal').style.display = 'block';
}


function closeModal() {
    document.getElementById('addAlbumModal').style.display = 'none';

    document.getElementById('addAlbumForm').reset();

    const errorMessages = document.querySelectorAll('.error-message');

    errorMessages.forEach(function(element) {
        element.innerText = "";
    });
}


window.onclick = function(event) {
    const addModal = document.getElementById('addAlbumModal');
    const viewModal = document.getElementById('viewAlbumModal');
    const modifModal = document.getElementById('modifyAlbumModal');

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


document.getElementById('addAlbumForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const name = document.getElementById('newAlbumName').value;
    const date = document.getElementById('newAlbumDate').value;
    const artistName = document.getElementById('newAlbumArtist').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    document.querySelectorAll('.error-message').forEach(el => el.innerText = "");

    fetch('http://localhost:8080/api/albums/add-album?userId=' + user.userID, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            albumNume: name,
            albumDataLansare: date,
            numeArtist: artistName
        })
    })
        .then(async response =>{
            if(response.ok){
                document.getElementById('addAlbumForm').reset();
                closeModal();
                loadAlbums();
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
    document.getElementById('viewAlbumModal').style.display = 'block';
}

function closeModalView() {
    document.getElementById('viewAlbumModal').style.display = 'none';
    document.getElementById('viewAlbumForm').reset();

}



function modifyAlbum(id) {
    albumIdToModify = id;

    const album = globalAlbumsList.find(s => s.albumId === id);

    const numeAlbum = album.albumNume || "";
    const dateAlbum = album.albumDataLansare || "";

    document.getElementById('modifyAlbumName').innerText = "Modify: " + numeAlbum;

    document.getElementById('oldAlbumName').value = numeAlbum;
    document.getElementById('oldAlbumDate').value = dateAlbum;

    openModalModify();
}


function openModalModify() {
    document.getElementById('modifyAlbumModal').style.display = 'block';
}


function closeModalModify() {
    document.getElementById('modifyAlbumModal').style.display = 'none';
    document.getElementById('modifyAlbumForm').reset();

    const errorIds = [
        'errorModif-albumNume',
        'errorModif-albumDate'
    ];

    errorIds.forEach(id => {
        const element = document.getElementById(id);
        if (element) {
            element.innerText = "";
        }
    });

}


document.getElementById('modifyAlbumForm').addEventListener('submit', function(e) {
    e.preventDefault();

    if (!albumIdToModify) return;

    const nume = document.getElementById('oldAlbumName').value;
    const data = document.getElementById('oldAlbumDate').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    document.querySelectorAll('.error-message').forEach(el => el.innerText = "");

    fetch(`http://localhost:8080/api/albums/update/${albumIdToModify}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            albumNume : nume,
            albumDataLansare : data
        })
    })
        .then(async response => {
            if (response.ok) {
                closeModalModify();
                loadAlbums();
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