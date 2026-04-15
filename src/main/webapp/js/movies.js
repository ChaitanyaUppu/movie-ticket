(function () {
  function apiUrl(path) {
    return window.movieBookApi ? window.movieBookApi(path) : path;
  }

  var grid = document.getElementById("grid");
  var empty = document.getElementById("empty");
  var loadError = document.getElementById("load-error");
  var qInput = document.getElementById("q");

  function render(list) {
    grid.innerHTML = "";
    empty.hidden = true;
    if (!list || list.length === 0) {
      empty.hidden = false;
      return;
    }
    list.forEach(function (m) {
      var card = document.createElement("article");
      card.className = "movie-card";
      card.innerHTML =
        "<h3>" + escapeHtml(m.title) + "</h3>" +
        "<div class=\"movie-meta\">" +
        escapeHtml(m.genre || "") +
        " · " +
        (m.durationMins ? m.durationMins + " min" : "—") +
        " · " +
        escapeHtml(m.language || "") +
        "</div>" +
        "<p class=\"movie-desc\">" + escapeHtml(m.description || "") + "</p>";
      grid.appendChild(card);
    });
  }

  function escapeHtml(s) {
    if (s == null) return "";
    var d = document.createElement("div");
    d.textContent = s;
    return d.innerHTML;
  }

  function showLoadError(message) {
    var detail = document.getElementById("load-error-detail");
    if (detail) detail.textContent = message;
    loadError.hidden = false;
  }

  function load(q) {
    loadError.hidden = true;
    if (window.location.protocol === "file:") {
      showLoadError(
        "Open this app through Tomcat (http://localhost:8080/…), not by double‑clicking the HTML file. Servlets do not run from disk."
      );
      return;
    }
    var url = apiUrl("api/movies");
    if (q) url += "?q=" + encodeURIComponent(q);
    fetch(url)
      .then(function (r) {
        return r.text().then(function (text) {
          var data;
          try {
            data = text ? JSON.parse(text) : null;
          } catch (ignore) {
            if (!r.ok) {
              throw new Error(
                "HTTP " +
                  r.status +
                  ". Tomcat returned a non‑JSON page — is the WAR deployed? Wrong context path?"
              );
            }
            throw new Error("Invalid response from server.");
          }
          if (!r.ok) {
            throw new Error((data && data.error) || "HTTP " + r.status);
          }
          if (data && data.error) {
            throw new Error(data.error);
          }
          return data;
        });
      })
      .then(render)
      .catch(function (err) {
        showLoadError(
          (err && err.message) ||
            "Network error. Is Tomcat running? Try: " +
              apiUrl("api/health") +
              " in the browser."
        );
      });
  }

  document.getElementById("btn-search").addEventListener("click", function () {
    load(qInput.value.trim() || null);
  });

  document.getElementById("btn-clear").addEventListener("click", function () {
    qInput.value = "";
    load(null);
  });

  qInput.addEventListener("keydown", function (e) {
    if (e.key === "Enter") {
      e.preventDefault();
      load(qInput.value.trim() || null);
    }
  });

  fetch(apiUrl("api/session"))
    .then(function (r) { return r.json(); })
    .then(function (data) {
      var hint = document.getElementById("login-hint");
      if (hint && !data.loggedIn) hint.hidden = false;
    })
    .catch(function () {});

  load(null);
})();
