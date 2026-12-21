import { useEffect, useId, useLayoutEffect, useRef, useState } from "react";
import styles from "./InfoTip.module.css";

export default function InfoTip({ text, label = "More information", id }) {
  const generatedId = useId();
  const tipId = id ?? `${generatedId}-tip`;
  const bubbleRef = useRef(null);
  const [isHovered, setIsHovered] = useState(false);
  const [isFocused, setIsFocused] = useState(false);
  const [isDismissed, setIsDismissed] = useState(false);
  const [shift, setShift] = useState(0);

  const isOpen = (isHovered || isFocused) && !isDismissed;

  useEffect(() => {
    if (!isOpen) return;

    const handleKeyDown = (e) => {
      if (e.key === "Escape") setIsDismissed(true);
    };

    document.addEventListener("keydown", handleKeyDown);
    return () => document.removeEventListener("keydown", handleKeyDown);
  }, [isOpen]);

  useLayoutEffect(() => {
    if (!isOpen || !bubbleRef.current) return;

    const margin = 16;
    const { right } = bubbleRef.current.getBoundingClientRect();
    const currentShift = Number.parseFloat(
      bubbleRef.current.style.getPropertyValue("--infotip-shift") || "0",
    );
    const overflow = right + currentShift - (window.innerWidth - margin);
    setShift(overflow > 0 ? overflow : 0);
  }, [isOpen]);

  const handleMouseEnter = () => {
    setIsHovered(true);
    setIsDismissed(false);
  };

  const handleFocus = () => {
    setIsFocused(true);
    setIsDismissed(false);
  };

  return (
    <span
      className={styles.infotip}
      onMouseEnter={handleMouseEnter}
      onMouseLeave={() => setIsHovered(false)}
    >
      <button
        type="button"
        className={styles.infotip__button}
        aria-label={label}
        aria-describedby={tipId}
        onFocus={handleFocus}
        onBlur={() => setIsFocused(false)}
      >
        <svg
          className={styles.infotip__icon}
          viewBox="0 0 24 24"
          aria-hidden="true"
          focusable="false"
        >
          <circle cx="12" cy="12" r="10" />
          <path d="M12 11v6M12 7.5v.01" />
        </svg>
      </button>
      <span
        ref={bubbleRef}
        id={tipId}
        role="tooltip"
        hidden={!isOpen}
        className={styles.infotip__bubble}
        style={{ "--infotip-shift": `${shift}px` }}
      >
        {text}
      </span>
    </span>
  );
}
