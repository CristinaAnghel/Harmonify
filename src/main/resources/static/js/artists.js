let globalArtistsList = [];
let artistIdToDelete = null;
let artistIdToModify = null;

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

    loadArtists();
});


function loadArtists() {
    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);

    fetch('http://localhost:8080/api/artists/all?userId=' + user.userID)
        .then(response => response.json())
        .then(data => {
            globalArtistsList = data;

            renderGrid(globalArtistsList);
        })
        .catch(err => console.error("Eroare incarcare artisti:", err));
}


function sortArtists(order) {
    console.log("Sortare pornita:", order);

    if (!globalArtistsList || globalArtistsList.length === 0) {
        console.warn("Lista de artisti e goala!");
        return;
    }

    if (order === 'asc') {
        globalArtistsList.sort((a, b) => {
            const numeA = (a.artistNume || "").toLowerCase();
            const numeB = (b.artistNume || "").toLowerCase();
            return numeA.localeCompare(numeB);
        });
    } else if (order === 'desc') {
        globalArtistsList.sort((a, b) => {
            const numeA = (a.artistNume || "").toLowerCase();
            const numeB = (b.artistNume || "").toLowerCase();
            return numeB.localeCompare(numeA);
        });
    }

    renderGrid(globalArtistsList);
}

function renderGrid(artistsList) {
    const grid = document.getElementById('artists-grid');
    grid.innerHTML = '';


    const addCard = document.createElement('div');
    addCard.className = 'artist-card add-card';
    addCard.onclick = function() { openModal(); };
    addCard.innerHTML = `<div class="add-icon">+</div><div class="add-text">Add Artist</div>`;
    grid.appendChild(addCard);


    artistsList.forEach(artist => {
        const card = document.createElement('div');
        card.className = 'artist-card';

        const imgUrl = artist.artistImage || 'https://via.placeholder.com/150';
        const nume = artist.artistNume || 'Unknown';

        card.innerHTML = `
            <button class="delete-btn" onclick="deleteArtist(${artist.artistID}, '${nume.replace(/'/g, "\\'")}', event)">✕</button>
            
            <img src="${imgUrl}" alt="${nume}" class="artist-img">
            <h3 class="artist-name">${nume}</h3>
            <button class="modif-btn" onclick="modifyArtist(${artist.artistID})">Modify Artist</button>
            <button class="view-btn" onclick="viewDetails(${artist.artistID}, '${nume}')">View Details</button>
        `;
        grid.appendChild(card);
    });
}


function deleteArtist(artistId, artistName, event) {
    if (event) event.stopPropagation();

    artistIdToDelete = artistId;

    document.getElementById('deleteArtistName').innerText = artistName || "Artist necunoscut";

    document.getElementById('deleteArtistModal').style.display = 'block';
}


function confirmDeleteAction() {
    if (!artistIdToDelete) return;

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) return;
    const user = JSON.parse(userString);


    fetch(`http://localhost:8080/api/artists/delete/${artistIdToDelete}?userId=${user.userID}`, {
        method: 'DELETE'
    })
        .then(response => {
            if (response.ok) {
                console.log("Artist sters cu succes:", artistIdToDelete);

                closeDeleteModal();

                loadArtists();
            } else {
                alert("Nu s-a putut sterge artistul. Verifica consola.");
                console.error("Eroare la stergere, status:", response.status);
            }
        })
        .catch(err => {
            console.error("Eroare retea:", err);
            alert("Eroare de conexiune la server.");
        });
}

function closeDeleteModal() {
    document.getElementById('deleteArtistModal').style.display = 'none';
    artistIdToDelete = null;
}


function viewDetails(id, numeArtist) {
    console.log("Vezi detalii pentru artistul cu ID:", id);

    document.getElementById('viewArtistName').innerText = numeArtist;

    openModalView();

    const songsList = document.getElementById('viewArtistSongsList');
    const albumsList = document.getElementById('viewArtistAlbumsList');

    songsList.innerHTML = '<li>Loading songs...</li>';
    albumsList.innerHTML = '<li>Loading albums...</li>';

    const userString = sessionStorage.getItem('userCurent');
    if (!userString) {
        console.error("Nu esti logat!");
        return;
    }
    const user = JSON.parse(userString);

    fetch(`http://localhost:8080/api/melodii/all?artistId=${id}&userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            songsList.innerHTML = '';

            if (data.length === 0) {
                songsList.innerHTML = '<li>Nu ai adăugat melodii pentru acest artist.</li>';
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


    fetch(`http://localhost:8080/api/albums/all?artistId=${id}&userId=${user.userID}`)
        .then(response => response.json())
        .then(data => {
            albumsList.innerHTML = '';

            if (data.length === 0) {
                albumsList.innerHTML = '<li>Nu ai adăugat albume pentru acest artist.</li>';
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


function searchArtist() {
    const input = document.getElementById('searchInput');
    const filter = input.value.toUpperCase();
    const grid = document.getElementById('artists-grid');
    const cards = grid.getElementsByClassName('artist-card');


    for (let i = 1; i < cards.length; i++) {
        const nameTag = cards[i].getElementsByClassName("artist-name")[0];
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
    document.getElementById('addArtistModal').style.display = 'block';
}

function closeModal() {
    document.getElementById('addArtistModal').style.display = 'none';

    document.getElementById('addArtistForm').reset();

    const errorMessages = document.querySelectorAll('.error-message');

    errorMessages.forEach(function(element) {
        element.innerText = "";
    });
}

window.onclick = function(event) {
    const addModal = document.getElementById('addArtistModal');
    const viewModal = document.getElementById('viewArtistModal');
    const modifModal = document.getElementById('modifyArtistModal');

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


document.getElementById('addArtistForm').addEventListener('submit', function(e) {
    e.preventDefault();

    const name = document.getElementById('newArtistName').value;
    const img = document.getElementById('newArtistImage').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    console.log("Adaugare artist:", name, img);

    fetch('http://localhost:8080/api/artists/add-artist?userId=' + user.userID, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            artistNume: name,
            artistAvatarUrl: img,
        })
    })
        .then(async response =>{
            if(response.ok){
                document.getElementById('addArtistForm').reset();
                closeModal();
                loadArtists();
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
    document.getElementById('viewArtistModal').style.display = 'block';
}

function closeModalView() {
    document.getElementById('viewArtistModal').style.display = 'none';
    document.getElementById('viewArtistForm').reset();

}


function modifyArtist(id) {
    artistIdToModify = id;

    const artist = globalArtistsList.find(s => s.artistID === id);

    const numeArtist = artist.artistNume || "";

    document.getElementById('modifyArtistName').innerText = "Modify: " + numeArtist;

    document.getElementById('oldArtistName').value = numeArtist;

    openModalModify();
}


function openModalModify() {
    document.getElementById('modifyArtistModal').style.display = 'block';
}


function closeModalModify() {
    document.getElementById('modifyArtistModal').style.display = 'none';
    document.getElementById('modifyArtistForm').reset();

    const errorIds = [
        'errorModif-melodieNume'
    ];

    errorIds.forEach(id => {
        const element = document.getElementById(id);
        if (element) {
            element.innerText = "";
        }
    });

}


document.getElementById('modifyArtistForm').addEventListener('submit', function(e) {
    e.preventDefault();

    if (!artistIdToModify) return;

    const nume = document.getElementById('oldArtistName').value;

    const user = JSON.parse(sessionStorage.getItem('userCurent'));

    document.querySelectorAll('.error-message').forEach(el => el.innerText = "");

    fetch(`http://localhost:8080/api/artists/update/${artistIdToModify}?userId=${user.userID}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            artistNume : nume
        })
    })
        .then(async response => {
            if (response.ok) {
                closeModalModify();
                loadArtists();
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