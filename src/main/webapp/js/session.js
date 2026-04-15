(function () {
  function basePath() {
    var path = window.location.pathname || "/";
    if (path.endsWith(".html")) {
      return path.replace(/[^/]+$/, "");
    }
    if (path.endsWith("/")) {
      return path;
    }
    var i = path.lastIndexOf("/");
    return i >= 0 ? path.slice(0, i + 1) : "/";
  }

  function apiUrl(path) {
    return basePath() + path.replace(/^\//, "");
  }

  window.movieBookApi = apiUrl;

  fetch(apiUrl("api/session"))
    .then(function (r) { return r.json(); })
    .then(function (data) {
      var login = document.getElementById("link-login");
      var reg = document.getElementById("link-register");
      var logout = document.getElementById("link-logout");
      var userArea = document.getElementById("user-area");
      if (!data.loggedIn) return;
      if (login) login.hidden = true;
      if (reg) reg.hidden = true;
      if (logout) logout.hidden = false;
      if (userArea) {
        userArea.hidden = false;
        userArea.innerHTML = "Hi, <strong>" + escapeHtml(data.username) + "</strong>";
      }
    })
    .catch(function () {});

  function escapeHtml(s) {
    var d = document.createElement("div");
    d.textContent = s;
    return d.innerHTML;
  }
})();
