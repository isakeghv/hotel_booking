import { useId, useState } from "react";
import IconButton from "../IconButton/IconButton";
import PopUpWindow from "../PopUpWindow/PopUpWindow";
import styles from "./ImageGallery.module.css";

export default function ImageGallery({ images = [], label = "images" }) {
  const [isOpen, setIsOpen] = useState(false);
  const [index, setIndex] = useState(0);
  const titleId = useId();

  const primaryIndex = Math.max(
    images.findIndex((image) => image.primary),
    0,
  );
  const primaryImage = images[primaryIndex];
  const currentImage = images[index];
  const hasSeveral = images.length > 1;

  const handleOpen = () => {
    setIndex(primaryIndex);
    setIsOpen(true);
  };

  const handleClose = () => {
    setIsOpen(false);
  };

  const handlePrevious = () => {
    setIndex((prev) => (prev - 1 + images.length) % images.length);
  };

  const handleNext = () => {
    setIndex((prev) => (prev + 1) % images.length);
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
        <PopUpWindow size="l" onExit={handleClose} labelledBy={titleId}>
          <div className={styles.gallery} onKeyDown={handleKeyDown}>
            <h2 id={titleId} className={styles.gallery__title}>
              Image {index + 1} of {images.length}
            </h2>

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
                      <IconButton
                        secondary
                        label="Previous image"
                        onClick={handlePrevious}
                      >
                        <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                          <path d="M15 6l-6 6 6 6" />
                        </svg>
                      </IconButton>
                    </div>
                    <div
                      className={`${styles.gallery__nav} ${styles["gallery__nav--next"]}`}
                    >
                      <IconButton
                        secondary
                        label="Next image"
                        onClick={handleNext}
                      >
                        <svg viewBox="0 0 24 24" aria-hidden="true" focusable="false">
                          <path d="M9 6l6 6-6 6" />
                        </svg>
                      </IconButton>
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
        </PopUpWindow>
      )}
    </>
  );
}
