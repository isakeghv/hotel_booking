import { useEffect, useId, useRef, useState } from "react";
import Button from "../Button/Button";
import styles from "./ImageGallery.module.css";

export default function ImageGallery({ images = [], label = "images" }) {
  const [isOpen, setIsOpen] = useState(false);
  const [index, setIndex] = useState(0);
  const dialogRef = useRef(null);
  const titleId = useId();

  const primaryIndex = Math.max(
    images.findIndex((image) => image.primary),
    0,
  );
  const primaryImage = images[primaryIndex];
  const currentImage = images[index];
  const hasSeveral = images.length > 1;

  useEffect(() => {
    const dialog = dialogRef.current;
    if (isOpen && dialog && !dialog.open) dialog.showModal();
  }, [isOpen]);

  const handleOpen = () => {
    setIndex(primaryIndex);
    setIsOpen(true);
  };

  const handleClose = () => {
    dialogRef.current?.close();
    setIsOpen(false);
  };

  const handlePrevious = () => {
    setIndex((prev) => (prev - 1 + images.length) % images.length);
  };

  const handleNext = () => {
    setIndex((prev) => (prev + 1) % images.length);
  };

  const handleCancel = (e) => {
    e.preventDefault();
    handleClose();
  };

  const handleClick = (e) => {
    if (e.target === dialogRef.current) handleClose();
  };

  const handleKeyDown = (e) => {
    if (!hasSeveral) return;
    if (e.key === "ArrowLeft") handlePrevious();
    if (e.key === "ArrowRight") handleNext();
  };

  if (!primaryImage) return null;

  return (
    <>
      <div className={styles.preview}>
        <img
          src={primaryImage.filePath}
          alt={primaryImage.altText ?? ""}
          className={styles.preview__img}
        />
        <button
          type="button"
          className={styles.preview__open}
          aria-label={`Open gallery with ${images.length} ${label}`}
          title="Open gallery"
          onClick={handleOpen}
        />
        {hasSeveral && (
          <span className={styles.preview__count} aria-hidden="true">
            {images.length} images
          </span>
        )}
      </div>

      {isOpen && (
        <dialog
          ref={dialogRef}
          className={styles.gallery}
          aria-labelledby={titleId}
          onCancel={handleCancel}
          onClick={handleClick}
          onKeyDown={handleKeyDown}
        >
          <div className={styles.gallery__content}>
            <header className={styles.gallery__header}>
              <h2 id={titleId} className={styles.gallery__title}>
                Image {index + 1} of {images.length}
              </h2>
              <Button
                icon
                type="button"
                aria="Close gallery"
                title="Close gallery"
                onClick={handleClose}
              >
                <svg
                  className={styles.gallery__icon}
                  viewBox="0 0 24 24"
                  aria-hidden="true"
                  focusable="false"
                >
                  <path d="M6 6l12 12M18 6L6 18" />
                </svg>
              </Button>
            </header>

            <figure className={styles.gallery__figure}>
              <div className={styles.gallery__stage}>
                <img
                  key={currentImage.imageId ?? index}
                  src={currentImage.filePath}
                  alt={currentImage.altText ?? ""}
                  className={styles.gallery__img}
                />

                {hasSeveral && (
                  <>
                    <div
                      className={`${styles.gallery__nav} ${styles["gallery__nav--previous"]}`}
                    >
                      <Button
                        icon
                        type="button"
                        aria="Previous image"
                        title="Previous image"
                        onClick={handlePrevious}
                      >
                        <svg
                          className={styles.gallery__icon}
                          viewBox="0 0 24 24"
                          aria-hidden="true"
                          focusable="false"
                        >
                          <path d="M15 6l-6 6 6 6" />
                        </svg>
                      </Button>
                    </div>
                    <div
                      className={`${styles.gallery__nav} ${styles["gallery__nav--next"]}`}
                    >
                      <Button
                        icon
                        type="button"
                        aria="Next image"
                        title="Next image"
                        onClick={handleNext}
                      >
                        <svg
                          className={styles.gallery__icon}
                          viewBox="0 0 24 24"
                          aria-hidden="true"
                          focusable="false"
                        >
                          <path d="M9 6l6 6-6 6" />
                        </svg>
                      </Button>
                    </div>
                  </>
                )}
              </div>

              {currentImage.imageText && (
                <figcaption className={styles.gallery__caption}>
                  {currentImage.imageText}
                </figcaption>
              )}
            </figure>
          </div>
        </dialog>
      )}
    </>
  );
}
