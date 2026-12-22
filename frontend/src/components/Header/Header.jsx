import { useCallback, useEffect, useLayoutEffect, useRef, useState } from "react";
import { Link, NavLink } from "react-router";
import styles from "./Header.module.css";
import { useAuth } from "../../contexts/AuthContext";
import Button from "../Button/Button";
import IconButton from "../IconButton/IconButton";
import { staff } from "../../utils/httpPaths";

const mainItems = [
  { to: "/", label: "Home" },
  { to: "/room-types", label: "Rooms" },
  { to: "/", label: "About" },
  { to: "/", label: "Contact" },
];

const customerItems = [
    {to: "/my-bookings", label: "My bookings"}
]

const staffItems = [
    {to: "/staff/extras", label: "Items and services"},
    {to: "/staff/users", label: "Users"},
    {to: "", label: "Bookings"}
]

const BookingsIcon = () => (
  <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
    <path d="M5 5h14v15H5zM5 10h14M9 3v4M15 3v4" />
  </svg>
);

const AccountIcon = () => (
  <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
    <circle cx="12" cy="8" r="4" />
    <path d="M4 20c1.5-4 4.5-6 8-6s6.5 2 8 6" />
  </svg>
);

export default function Header({ children }) {
  const { permissionLevel, signOut, accessToken } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);
  const headerRef = useRef(null);
  const menuButtonRef = useRef(null);
  const panelRef = useRef(null);

  const isCustomer = accessToken && permissionLevel == 0;
  const isStaff = accessToken && permissionLevel > 0;

  const closeMenu = useCallback((returnFocus = true) => {
    setMenuOpen(false);
    if (returnFocus) menuButtonRef.current?.querySelector("button")?.focus();
  }, []);

  useLayoutEffect(() => {
    if (!menuOpen) return;
    const header = headerRef.current;
    header?.style.setProperty("--header-height", `${header.offsetHeight}px`);
  }, [menuOpen]);

  useEffect(() => {
    if (!menuOpen) return;

    const main = document.querySelector("main");
    main?.setAttribute("inert", "");
    panelRef.current?.querySelector("a, button")?.focus();

    const handleEscape = (event) => {
      if (event.key === "Escape") closeMenu();
    };
    document.addEventListener("keydown", handleEscape);
    return () => {
      main?.removeAttribute("inert");
      document.removeEventListener("keydown", handleEscape);
    };
  }, [menuOpen, closeMenu]);

  const handleSignOut = () => {
    setMenuOpen(false);
    signOut();
  };

  const rowClass = ({ isActive }) =>
    `${styles.panel__row} ${isActive ? styles["panel__row--current"] : ""}`;

  return (
    <>
      {menuOpen && (
        <div
          className={styles.overlay}
          aria-hidden="true"
          onClick={() => closeMenu()}
        />
      )}

      <header
        ref={headerRef}
        className={`${styles.header} ${menuOpen ? styles["header--open"] : ""}`}
      >
        <div className={styles.header__inner}>
          <Link to="/" className={styles.brand}>
            Hotel Booking
          </Link>

          <div className={styles.actions}>
            {children}

          <div ref={menuButtonRef} className={styles.menuButton}>
            <IconButton
              secondary
              label={menuOpen ? "Close menu" : "Open menu"}
              expanded={menuOpen}
              controls="nav-panel"
              onClick={() => (menuOpen ? closeMenu() : setMenuOpen(true))}
            >
              <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                {menuOpen ? (
                  <path d="M6 6l12 12M18 6L6 18" />
                ) : (
                  <path d="M4 7h16M4 12h16M4 17h16" />
                )}
              </svg>
            </IconButton>
          </div>
          </div>
        </div>

        {menuOpen && (
          <div id="nav-panel" ref={panelRef} className={styles.panel}>
            <div className={styles.panel__inner}>
            <nav aria-label="Main">
              <ul className={styles.panel__group}>
                {mainItems.map((item, i) => {
                  return (
                    <li key={i}>
                      <NavLink
                        to={item.to}
                        end
                        className={rowClass}
                        onClick={() => closeMenu(false)}
                      >
                        {item.label}
                      </NavLink>
                    </li>
                  );
                })}
              </ul>
            </nav>

            <section className={styles.panel__section} aria-labelledby="panel-account">
              <p id="panel-account" className={styles.panel__heading}>
                Account
              </p>
              <ul className={styles.panel__group}>
                {isCustomer && (
                  <>
                  {
                  customerItems.map((item, i) => (
                  <li key={i}>
                      <NavLink
                        to={item.to}
                        className={rowClass}
                        onClick={() => closeMenu(false)}
                      >
                        <BookingsIcon />
                        {item.label}
                      </NavLink>
                    </li>
                  ))
                  } 
                  </>
                )}
                {isStaff && (
                  <>
                  {
                  staffItems.map((item, i) => (
                  <li key={i}>
                      <NavLink
                        to={item.to}
                        className={rowClass}
                        onClick={() => closeMenu(false)}
                      >
                        {item.label}
                      </NavLink>
                    </li>
                  ))
                  } 
                  </>
                )}
                {!accessToken && (
                  <>
                    <li>
                      <NavLink
                        to="/signin"
                        className={rowClass}
                        onClick={() => closeMenu(false)}
                      >
                        <AccountIcon />
                        Sign in
                      </NavLink>
                    </li>
                    <li>
                      <NavLink
                        to="/"
                        end
                        className={rowClass}
                        onClick={() => closeMenu(false)}
                      >
                        <AccountIcon />
                        Sign up
                      </NavLink>
                    </li>
                  </>
                )}
              </ul>
            </section>

            {accessToken && (
              <div className={`${styles.panel__section} ${styles.signout}`}>
                <Button
                  type="button"
                  danger
                  text="Sign out"
                  onClick={handleSignOut}
                />
              </div>
            )}
            </div>
          </div>
        )}
      </header>
    </>
  );
}
