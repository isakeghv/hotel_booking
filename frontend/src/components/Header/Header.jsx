import { useEffect, useRef, useState } from "react";
import { Link, NavLink } from "react-router";
import styles from "./Header.module.css";
import { useAuth } from "../../contexts/AuthContext";
import LinkButton from "../LinkButton/LinkButton";
import Button from "../Button/Button";
import Cart from "../Cart/Cart";

export default function Header({children}) {
  const { permissionLevel, signOut, accessToken } = useAuth();
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef(null);

  const navItems = [
    { to: "/", label: "Home" },
    { to: "/", label: "Rooms" },
    { to: "/", label: "About" },
    { to: "/", label: "Contact" },
  ];

  const customerItems = [
    { to: "/my-bookings", label: "My bookings" }
];

  if (permissionLevel == 0) navItems.push(...customerItems);

  useEffect(() => {
    if (!menuOpen) return;

    const handleClickOutside = (event) => {
      if (!menuRef.current?.contains(event.target)) setMenuOpen(false);
    };
    const handleEscape = (event) => {
      if (event.key === "Escape") setMenuOpen(false);
    };

    document.addEventListener("mousedown", handleClickOutside);
    document.addEventListener("keydown", handleEscape);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
      document.removeEventListener("keydown", handleEscape);
    };
  }, [menuOpen]);

  const navLinkClass = ({ isActive }) =>
    isActive ? `${styles.navLink} ${styles.navLinkActive}` : styles.navLink;

  const accountActions = (
    <>
      {accessToken && <Button text="Sign out" danger onClick={signOut} />}
      {!accessToken && (
        <ul className={styles.register__list}>
          <li className={styles.register__item}>
            <LinkButton success to="/" text="Sign up" />
          </li>
          <li className={styles.register__item}>
            <LinkButton to="/signin" text="Sign in" />
          </li>
        </ul>
      )}
    </>
  );

  return (
    <header className={styles.header}>
      <Link to="/" className={styles.brand}>
        Hotel Booking
      </Link>

      <nav className={styles.register__nav}>
        {children}
        {accountActions}
        </nav>

      <div ref={menuRef}>
        <button
          type="button"
          className={styles.iconButton}
          aria-label="Open navigation menu"
          aria-expanded={menuOpen}
          onClick={() => setMenuOpen((open) => !open)}
        >
          <svg viewBox="0 0 24 24" width="24" height="24" aria-hidden="true">
            <path d="M4 7h16M4 12h16M4 17h16" />
          </svg>
        </button>

        {menuOpen && (
          <>
            <div
              className={styles.backdrop}
              aria-hidden="true"
              onClick={() => setMenuOpen(false)}
            />
            <nav className={styles.drawer}>
              <div className={styles.drawerHeader}>
                <span className={styles.drawerTitle}>Menu</span>
                <button
                  type="button"
                  className={styles.iconButton}
                  aria-label="Close navigation menu"
                  onClick={() => setMenuOpen(false)}
                >
                  <svg
                    viewBox="0 0 24 24"
                    width="24"
                    height="24"
                    aria-hidden="true"
                  >
                    <path d="M6 6l12 12M18 6L6 18" />
                  </svg>
                </button>
              </div>
              <ul className={styles.navList}>
                {navItems.map((item, i) => {
                  return (
                    <li key={i}>
                      <NavLink
                        to={item.to}
                        end
                        className={navLinkClass}
                        onClick={() => setMenuOpen(false)}
                      >
                        {item.label}
                      </NavLink>
                    </li>
                  );
                })}
              </ul>
              <div className={styles.drawerFooter}>
                {children}
                {accountActions}
                </div>
            </nav>
          </>
        )}
      </div>
    </header>
  );
}
