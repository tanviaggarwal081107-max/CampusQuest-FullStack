
import React, { useState } from "react";

function Icon({ type }) {
  const paths = {
    sticker: (
      <>
        <path d="M9 3h6v10h-6z" />
        <path d="M7 7H4v12h12v-3" />
        <path d="M10 7h4M10 10h4M10 13h4" />
      </>
    ),
    home: (
      <>
        <path d="M3 11.5 12 4l9 7.5" />
        <path d="M5.5 10v9h13v-9M9.5 19v-5h5v5" />
      </>
    ),
  };

  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      {paths[type]}
    </svg>
  );
}

function Home() {
  const [darkMode, setDarkMode] = useState(false);

  return (
    <div className={`dashboard ${darkMode ? "dark" : ""}`}>
      <aside className="sidebar">
        <div className="sidebar-logo">
          <span className="brand-mark"><Icon type="sticker" /></span>
        </div>

        <nav className="sidebar-nav" aria-label="Main navigation">
          <button className="nav-item active" aria-label="Home">
            <Icon type="home" />
          </button>
          <button className="nav-item" aria-label="Documents">
            <span className="nav-label">Documents</span>
          </button>
        </nav>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <button className="search-pill" aria-label="Search"></button>
          <div className="topbar-actions">
            <button className="top-icon" aria-label="Create">+</button>
            <button className="avatar" aria-label="Profile"></button>
          </div>
        </header>

        <main className="main-content">
          <section className="page-card">
            <article className={`quest-card ${darkMode ? "quest-card-dark" : ""}`}>
              <h1>Home - Hasan nahi Karam dilaa</h1>
              <p>
                This is a reusable Card component
                <br />
                with name and Dark Mode in prop.
              </p>
              <div className="mode-row">
                <span>Dark Mode is</span>
                <button
                  type="button"
                  className={`toggle ${darkMode ? "on" : ""}`}
                  onClick={() => setDarkMode((value) => !value)}
                  aria-label="Toggle dark mode"
                  aria-pressed={darkMode}
                >
                  <span>{darkMode ? "ON" : "OFF"}</span>
                </button>
              </div>
            </article>
          </section>
        </main>
      </div>
    </div>
  );
}

export default Home;
