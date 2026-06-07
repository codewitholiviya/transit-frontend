const API = 'http://localhost:8080/api/routes';
let allRoutes = [];
let currentType = 'ALL';
let currentCity = 'ALL';
let showDelayedOnly = false;

const CITIES = ['Kolkata','Delhi','Mumbai','Bangalore','Chennai','Hyderabad','Pune'];
const TYPE_ICONS = { METRO: '🚇', BUS: '🚌', TRAIN: '🚆' };
const DELAY_REASON_KEYS = ['SIGNAL','TECHNICAL','WEATHER','CROWDING','ACCIDENT'];

function getDelayReasonKey(route) {
    const seed = route.routeNumber.charCodeAt(0) + route.routeNumber.length;
    return DELAY_REASON_KEYS[seed % DELAY_REASON_KEYS.length];
}

function speakDelayReason(text) {
    if ('speechSynthesis' in window) {
        window.speechSynthesis.cancel();
        const utterance = new SpeechSynthesisUtterance(text);
        if (currentLang === 'bn') {
            utterance.lang = 'bn-IN';
        } else if (currentLang === 'hi') {
            utterance.lang = 'hi-IN';
        } else {
            utterance.lang = 'en-IN';
        }
        utterance.rate = 0.9;
        utterance.pitch = 1;
        window.speechSynthesis.speak(utterance);
    } else {
        alert('Your browser does not support speech.');
    }
}

function applyLangToPage() {
    

    

    

    document.getElementById('nav-site-name').textContent = t('siteName');
    document.getElementById('nav-home').textContent = t('home');
    document.getElementById('nav-book').textContent = t('bookTicket');
    document.getElementById('nav-about').textContent = t('about');
    document.getElementById('nav-login').textContent = t('login');
    document.getElementById('nav-signup').textContent = t('signup');
   // document.getElementById('header-title').textContent = t('siteName');
    //document.getElementById('header-tagline').textContent = t('tagline');
   // document.getElementById('stat-total-label').textContent = t('totalRoutes');
    //document.getElementById('stat-delayed-label').textContent = t('delayed');
    //document.getElementById('stat-ontime-label').textContent = t('onTime');
    document.getElementById('btn-all').textContent = t('allTypes');
    document.getElementById('btn-metro').textContent = '🚇 ' + t('metro');
    document.getElementById('btn-bus').textContent = '🚌 ' + t('bus');
    document.getElementById('btn-train').textContent = '🚆 ' + t('train');
    document.getElementById('btn-delayed').textContent = t('delayedOnly');
    document.getElementById('search-input').placeholder = t('searchPlaceholder');
    document.getElementById('footer-site').textContent = t('siteName');
    document.getElementById('footer-desc').textContent = t('footerDesc');
    document.getElementById('footer-links-title').textContent = t('footerLinks');
    document.getElementById('footer-contact-title').textContent = t('footerContact');
    document.getElementById('footer-home').textContent = t('home');
    document.getElementById('footer-book').textContent = t('bookTicket');
    document.getElementById('footer-about').textContent = t('about');
    document.getElementById('footer-rights').textContent = t('footerRights');
   
    document.querySelectorAll('.lang-switcher button').forEach(b => b.classList.remove('active-lang'));
    const activeBtn = document.getElementById('lang-' + currentLang);
    if (activeBtn) activeBtn.classList.add('active-lang');
}

async function loadRoutes() {
    try {

        console.log("Fetching routes from:", API);

        const res = await fetch(API);

        console.log("Status:", res.status);

        if (!res.ok) {
            throw new Error("HTTP Error: " + res.status);
        }

        allRoutes = await res.json();

        console.log("Routes Loaded:", allRoutes);

        updateStats();
        renderCityButtons();
        applyFilters();

    } catch (e) {

        console.error("ERROR:", e);

        document.getElementById("routes-container").innerHTML =
            `<div class="no-results">
                ⚠️ Cannot connect to server<br>
                ${e.message}
             </div>`;
    }
}

function updateStats() {
    const total = allRoutes.length;
    const delayed = allRoutes.filter(r => r.delayMinutes > 0).length;
    //document.getElementById('stat-total').textContent = total;
    //document.getElementById('stat-delayed').textContent = delayed;
    //document.getElementById('stat-ontime').textContent = total - delayed;
}

function renderCityButtons() {
    const row = document.getElementById('city-row');
    row.innerHTML = `<button class="city-btn active" onclick="filterCity('ALL',this)">${t('allCities')}</button>`;
    CITIES.forEach(city => {
        const has = allRoutes.some(r =>
            r.name.includes(city) ||
            r.from.includes(city) ||
            r.to.includes(city)
        );
        if (has) {
            row.innerHTML += `<button class="city-btn" onclick="filterCity('${city}',this)">${city}</button>`;
        }
    });
}

function applyFilters() {
    const query = document.getElementById('search-input').value.toLowerCase();
    let filtered = [...allRoutes];

    if (currentType !== 'ALL') {
        filtered = filtered.filter(r => r.type === currentType);
    }
    if (currentCity !== 'ALL') {
        filtered = filtered.filter(r =>
            r.name.includes(currentCity) ||
            r.from.includes(currentCity) ||
            r.to.includes(currentCity)
        );
    }
    if (showDelayedOnly) {
        filtered = filtered.filter(r => r.delayMinutes > 0);
    }
    if (query) {
        filtered = filtered.filter(r =>
            r.name.toLowerCase().includes(query) ||
            r.from.toLowerCase().includes(query) ||
            r.to.toLowerCase().includes(query) ||
            r.routeNumber.toLowerCase().includes(query)
        );
    }

    renderRoutes(filtered);
}

function renderRoutes(routes) {
    const container = document.getElementById('routes-container');
    if (!routes.length) {
        container.innerHTML = `<div class="no-results">🔍 ${t('noResults')}</div>`;
        return;
    }

    container.innerHTML = routes.map(r => {
        const reasonKey = getDelayReasonKey(r);
        const reasonText = LANG[currentLang].delayReasons[reasonKey];
        const listenLabel = currentLang === 'bn' ? 'শুনুন' : currentLang === 'hi' ? 'सुनें' : 'Listen';

        return `
        <div class="route-card ${r.delayMinutes > 0 ? 'is-delayed' : ''}">
            <div class="card-header ${r.type.toLowerCase()}">
                <div class="header-left">
                    <div class="type-icon">${TYPE_ICONS[r.type] || '🚌'}</div>
                    <div>
                        <div class="route-num">${r.routeNumber}</div>
                        <div class="route-line">${r.type}</div>
                    </div>
                </div>
                <div class="delay-badge ${r.delayMinutes === 0 ? 'on-time' : 'delayed'}">
                    ${r.delayMinutes === 0 ? '✅ ' + t('onTime') : '⚠️ +' + r.delayMinutes + ' min'}
                </div>
            </div>
            <div class="card-body">
                <div class="route-title">${r.name}</div>
                <div class="route-path">📍 ${r.from} → ${r.to}</div>
                <div class="times-row">
                    <div class="time-item">
                        <label>${t('scheduled')}</label>
                        <span>${r.scheduledArrival}</span>
                    </div>
                    <div class="time-item">
                        <label>${t('actual')}</label>
                        <span class="${r.delayMinutes > 0 ? 'delayed' : ''}">${r.actualArrival}</span>
                    </div>
                    <div class="time-item">
                        <label>${t('progress')}</label>
                        <span>${r.progressPercent}%</span>
                    </div>
                </div>
                <div class="progress-wrap">
                    <div class="progress-label">
                        <span>${r.from}</span>
                        <span>${r.to}</span>
                    </div>
                    <div class="progress-bar">
                        <div class="progress-fill" style="width:${r.progressPercent}%"></div>
                    </div>
                </div>
                ${r.delayMinutes > 0 ? `
                <div class="delay-reason-box">
                    <strong>⚠️ ${t('delayReason')}</strong>
                    <div style="display:flex; align-items:center; gap:8px; margin-top:4px;">
                        <span>${reasonText}</span>
                        <button onclick="speakDelayReason('${reasonText.replace(/'/g, "&#39;")}')"
                            style="flex-shrink:0; background:#9a3412; color:white; border:none; border-radius:6px; padding:4px 10px; cursor:pointer; font-size:11px; display:flex; align-items:center; gap:4px;">
                            🔊 ${listenLabel}
                        </button>
                    </div>
                </div>` : ''}
                <div class="stops-list">
                    <div class="stops-title">${t('stops')}</div>
                    ${r.stops.map(s => `
                        <div class="stop-item ${s.status === 'CURRENT' ? 'current-stop' : ''}">
                            <div class="stop-dot ${s.status.toLowerCase()}"></div>

                            <span class="stop-name ${s.status.toLowerCase()}">
                                ${s.name}
                            </span>

                            <span class="stop-time">
                                🕒 ${s.scheduledTime}
                            </span>

                            <span class="stop-time">
                                🚇 ${s.actualTime}
                            </span>

                            <span class="stop-time">
                                ${s.status}
                            </span>
                        </div>
                    `).join('')}
                </div>
            </div>
        </div>
        `;
    }).join('');

    

    
}

function filterType(type, btn) {
    currentType = type;
    document.querySelectorAll('.filter-btn:not(.city-btn):not(.delayed-filter)')
        .forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    applyFilters();
}

function filterCity(city, btn) {
    currentCity = city;
    document.querySelectorAll('.city-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    applyFilters();
}

function toggleDelayed(btn) {
    showDelayedOnly = !showDelayedOnly;
    btn.classList.toggle('active', showDelayedOnly);
    applyFilters();
}

applyLangToPage();
loadRoutes();
const userName = localStorage.getItem("userName");

if (userName) {
    document.getElementById("welcome-user").innerHTML = "\u{1F44B} Welcome <span>" + userName + "</span>";

    document.getElementById("nav-login").style.display = "none";
    document.getElementById("nav-signup").style.display = "none";
    document.getElementById("logout-btn").style.display = "inline-block";
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    localStorage.removeItem("userName");

    window.location.href = "index.html";
}
//const map = L.map('map').setView([22.5726, 88.3639], 13);
///
//L.tileLayer(
//'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
//{
   // maxZoom: 19
//}
//).addTo(map);

//const vehicleMarker = L.marker([22.5726, 88.3639])
//.addTo(map)
//.bindPopup("🚇 KOL-BL");
//async function loadVehicleLocation() {

    //const response =
        //await fetch(
           // "http://localhost:8080/api/location/KOL-BL"
       // );

    //const data = await response.json();

    //vehicleMarker.setLatLng([
        //data.latitude,
       // data.longitude
    //]);

    //map.setView([
        //data.latitude,
       // data.longitude
   // ]);
//}

//loadVehicleLocation();


//async function loadRoutes() {
   // try {
        //const res = await fetch(API);

       // console.log("Response:", res);

        //allRoutes = await res.json();

        //console.log("Routes:", allRoutes);

       // updateStats();
       // renderCityButtons();
       // applyFilters();

   // } catch(e) {
      //  console.error(e);

        //document.getElementById('routes-container').innerHTML =
           // `<div class="no-results">Server Error</div>`;
   // }
//}
//const socket =
//new SockJS(
//'http://localhost:8080/ws'
//);

//const stompClient =
//Stomp.over(socket);

//stompClient.connect(
//{},
//function() {

   // stompClient.subscribe(
    //'/topic/location',

    //function(message) {

        //const data =
        //JSON.parse(
        //message.body
        //);

      //  vehicleMarker.setLatLng([
            //data.latitude,
            //data.longitude
       // ]);

        //map.panTo([
           // data.latitude,
           // data.longitude
        //]);
   // });
//});
//
 




const socket = new SockJS(
    "http://localhost:8080/ws"
);


const stompClient = Stomp.over(socket);

stompClient.connect({}, () => {

    console.log("WebSocket Connected");

    stompClient.subscribe("/topic/journey", message => {

    console.log("Journey Update:", message.body);

    const data = JSON.parse(message.body);

    // UI update code
            console.log(vehicle);

            loadRoutes();
        }
    );
});