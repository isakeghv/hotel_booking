import { useEffect, useState } from "react";
import { useAuth } from "../../contexts/AuthContext";
import styles from "./StaffRoomTypePage.module.css";
import api from "../../services/callService";
import { useNavigate, useParams } from "react-router";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import Button from "../../components/Button/Button";
import Form from "../../components/Form/Form";
import Input from "../../components/Input/Input";
import Select from "../../components/Select/Select";
import Checkbox from "../../components/Checkbox/Checkbox";
import InfoTip from "../../components/InfoTip/InfoTip";
import StatusChip from "../../components/StatusChip/StatusChip";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import Loading from "../../components/Loading/Loading";
import {
  emptyBedForm,
  emptyExtraForm,
  emptyImageForm,
} from "./fieldDefaults.js";

export default function StaffRoomTypePage() {
  const { accessToken, permissionLevel, isFetchingToken } = useAuth();
  const { roomTypeID } = useParams();
  const [isLoading, setIsLoading] = useState(true);
  const [loadingText, setLoadingText] = useState("Loading room type");
  const [err, setErr] = useState(null);
  const [room, setRoom] = useState(null);
  const [bedTypes, setBedTypes] = useState(null);
  const [extraCategories, setExtraCategories] = useState(null);
  const [isFetchingOptions, setIsFetchingOptions] = useState(false);
  const [variants, setVariants] = useState(null);
  const [bedForm, setBedForm] = useState(emptyBedForm);
  const [extraForm, setExtraForm] = useState(emptyExtraForm);
  const [imageForm, setImageForm] = useState(emptyImageForm);
  const [primaryTarget, setPrimaryTarget] = useState(null);
  const [showBedPopUp, setShowBedPopUp] = useState(false);
  const [showExtraPopUp, setShowExtraPopUp] = useState(false);
  const navigate = useNavigate();

  const canEdit = accessToken && [2, 3].includes(permissionLevel);

  const handleGetRoomInfo = async () => {
    const res = await api.inventory.singleRoomType(roomTypeID);

    if (!res.ok) {
      setErr(res);
      return;
    }

    setRoom(res.data.room);
  };

  const handleSetLoadingText = (text) => {
    setLoadingText(text);
    setIsLoading(true);
  };

  const handleGetExtrasList = async () => {
    const res = await api.inventory.getNewRoomTypeExtras(
      accessToken,
      roomTypeID,
    );

    if (!res.ok) {
      setErr(res);
      return;
    }

    setExtraCategories(res.data.extras);
  };

  const handleGetBeds = async () => {
    const res = await api.inventory.getBeds(accessToken);

    if (!res.ok) {
      setErr(res);
      return;
    }

    setBedTypes(res.data.bedTypes);
  };

  const handleLoadPage = async () => {
    await handleGetRoomInfo();
    setIsLoading(false);
  };

  const handleOpenBedPopUp = async () => {
    setShowBedPopUp(true);
    if (bedTypes !== null) return;

    setIsFetchingOptions(true);
    await handleGetBeds();
    setIsFetchingOptions(false);
  };

  const handleOpenExtraPopUp = async () => {
    setShowExtraPopUp(true);
    if (extraCategories !== null) return;

    setIsFetchingOptions(true);
    await handleGetExtrasList();
    setIsFetchingOptions(false);
  };

  const handleChangeResponse = async (res) => {
    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setLoadingText("Loading updated room type");
    await handleGetRoomInfo();
    setIsLoading(false);
  };

  const handleAddExtra = async () => {
    setShowExtraPopUp(false);
    handleSetLoadingText(`Adding ${selectedExtra?.name ?? "extra"}`);

    const res = await api.inventory.addExtraToRoomType(
      accessToken,
      roomTypeID,
      extraForm.extraID,
      Number(extraForm.amount),
      extraForm.showAmount,
    );
    setExtraForm(emptyExtraForm);
    setExtraCategories(null);
    await handleChangeResponse(res);
  };

  const handleAddBed = async () => {
    setShowBedPopUp(false);
    handleSetLoadingText(`Adding ${selectedBed?.name ?? "bed"}`);

    const res = await api.inventory.addBedToRoomType(
      accessToken,
      roomTypeID,
      bedForm.bedID,
      Number(bedForm.amount),
    );
    setBedForm(emptyBedForm);
    await handleChangeResponse(res);
  };

  const handleUploadImage = async () => {
    const data = new FormData();
    const imageData = {
      altText: imageForm.altText.trim(),
      imageText: imageForm.imageText.trim(),
      primary: imageForm.primary,
    };
    const imageDataBlob = new Blob([JSON.stringify(imageData)], {
      type: "application/json",
    });
    data.append("data", imageDataBlob);
    data.append("image", imageForm.file);

    handleSetLoadingText("Uploading image");

    const res = await api.inventory.uploadRoomTypeImage(
      accessToken,
      roomTypeID,
      data,
    );
    setImageForm(emptyImageForm);
    await handleChangeResponse(res);
  };

  const handleSetPrimaryImage = async (imageID) => {
    setPrimaryTarget(null);
    handleSetLoadingText("Changing primary image");
    setIsLoading(true);

    const res = await api.inventory.setPrimaryImage(
      accessToken,
      roomTypeID,
      imageID,
    );
    await handleChangeResponse(res);
  };

  const handleGetVariants = async () => {
    handleSetLoadingText("Loading variants");

    const res = await api.inventory.roomTypeVariants(accessToken, roomTypeID);

    setIsLoading(false);
    if (!res.ok) {
      setErr(res);
      return;
    }

    setVariants(res.data.roomType.variants);
  };

  const handleNavigateRooms = () => {
    console.log(`/staff/rooms?filterType=${roomTypeID}`);
  };

  const handleNavigateNewVariant = () => {
    navigate(`/staff/room-types/${roomTypeID}/variants/new`);
  };

  useEffect(() => {
    if (!isFetchingToken) handleLoadPage();
  }, [isFetchingToken]);

  if (isFetchingToken || isLoading) return <LoadingPage text={loadingText} />;

  if (err) return <ErrorPage errorResponse={err} />;

  const selectableExtras = extraCategories ?? [];

  const selectedCategory = selectableExtras.find((category) =>
    category.extras.some((extra) => extra.extraId === extraForm.extraID),
  );
  const selectedExtra = selectedCategory?.extras.find(
    (extra) => extra.extraId === extraForm.extraID,
  );

  const roomBedNames = room.beds.map((bed) => bed.name);
  const selectableBeds = (bedTypes ?? []).filter(
    (bed) => !roomBedNames.includes(bed.name),
  );
  const selectedBed = selectableBeds.find((bed) => bed.bedId === bedForm.bedID);

  return (
    <article className={styles.page} aria-labelledby="room-type-title">
      <header className={styles.page__header}>
        <h1 id="room-type-title" className={styles.page__title}>
          {room.name}
        </h1>
      </header>

      <div className={styles.overview}>
        {room.descriptions.length > 0 && (
          <section
            className={styles.overview__main}
            aria-labelledby="descriptions-title"
          >
            <h2 id="descriptions-title" className={styles.section__title}>
              Description
            </h2>
            {room.descriptions.map((description, i) => (
              <div key={description.title ?? i} className={styles.description}>
                {description.title && (
                  <h3 className={styles.description__title}>
                    {description.title}
                  </h3>
                )}
                {description.information.map((text, j) => (
                  <p key={j} className={styles.description__text}>
                    {text}
                  </p>
                ))}
              </div>
            ))}
          </section>
        )}

        <aside className={styles.overview__aside} aria-label="Key facts">
          <dl className={styles.facts}>
            <div className={styles.facts__item}>
              <dt className={styles.facts__term}>Price per night</dt>
              <dd className={styles.facts__value}>{room.price} USD</dd>
            </div>
            <div className={styles.facts__item}>
              <dt className={styles.facts__term}>Capacity</dt>
              <dd className={styles.facts__value}>
                {room.capacity} {room.capacity === 1 ? "guest" : "guests"}
              </dd>
            </div>
          </dl>
          <Button
            secondary
            type="button"
            text="View rooms of this type"
            onClick={handleNavigateRooms}
          />
        </aside>
      </div>

      <div className={styles.details}>
        <section className={styles.panel} aria-labelledby="beds-title">
          <header className={styles.panel__header}>
            <h2 id="beds-title" className={styles.panel__title}>
              Beds
            </h2>
            {canEdit && (
              <Button
                size="s"
                type="button"
                text="Add bed"
                onClick={handleOpenBedPopUp}
              />
            )}
          </header>
          <div className={styles.panel__content}>
            {room.beds.length > 0 ? (
              <ul className={styles.list}>
                {room.beds.map((bed) => (
                  <li key={bed.name} className={styles.list__item}>
                    <span className={styles.list__name}>
                      {bed.amount} × {bed.name}
                    </span>
                    <span className={styles.list__detail}>
                      {bed.width} × {bed.height}, capacity {bed.capacity}
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className={styles.section__empty}>
                This room type has no beds.
              </p>
            )}
          </div>
        </section>

        <section className={styles.panel} aria-labelledby="extras-title">
          <header className={styles.panel__header}>
            <h2 id="extras-title" className={styles.panel__title}>
              Included extras
            </h2>
            {canEdit && (
              <Button
                size="s"
                type="button"
                text="Add extra"
                onClick={handleOpenExtraPopUp}
              />
            )}
          </header>
          <div className={styles.panel__content}>
            {room.includes.length > 0 ? (
              <ul className={styles.list}>
                {room.includes.map((extra) => (
                  <li key={extra.extraId} className={styles.list__item}>
                    <span className={styles.list__name}>
                      {extra.amount !== null && `${extra.amount} × `}
                      {extra.name}
                    </span>
                  </li>
                ))}
              </ul>
            ) : (
              <p className={styles.section__empty}>
                This room type includes no extras.
              </p>
            )}
          </div>
        </section>
      </div>

      <section
        className={`${styles.section} ${canEdit ? styles["section--edit"] : ""}`}
        aria-labelledby="images-title"
      >
        <h2 id="images-title" className={styles.section__title}>
          Images
        </h2>
        <div className={styles.section__content}>
          {room.images.length > 0 ? (
            <ul className={styles.images}>
              {room.images.map((image) => (
                <li
                  key={image.imageId}
                  className={`${styles.image} ${image.primary ? styles["image--primary"] : ""}`}
                >
                  <img
                    src={image.filePath}
                    alt={image.altText}
                    className={styles.image__img}
                  />
                  <div className={styles.image__content}>
                    {image.primary && (
                      <StatusChip status="success" text="Primary image" />
                    )}
                    {image.imageText && (
                      <p className={styles.image__text}>{image.imageText}</p>
                    )}
                    {canEdit && !image.primary && (
                      <div className={styles.image__actions}>
                        <Button
                          secondary
                          size="s"
                          type="button"
                          text="Set as primary"
                          aria={`Set "${image.altText}" as primary image`}
                          onClick={() => setPrimaryTarget(image)}
                        />
                      </div>
                    )}
                  </div>
                </li>
              ))}
            </ul>
          ) : (
            <p className={styles.section__empty}>
              This room type has no images.
            </p>
          )}
        </div>

        {canEdit && (
          <div className={styles.section__edit}>
            <Form onSubmit={handleUploadImage}>
              <h3 className={styles.edit__title}>Upload an image</h3>
              <Input
                id="image-file"
                type="file"
                label="Image"
                accept="image/*"
                onChange={(file) => setImageForm((prev) => ({ ...prev, file }))}
              />
              <Input
                id="image-alt"
                label="Alt text"
                help="Describes the image for guests who can't see it. 5 to 100 characters"
                minLength={5}
                maxLength={100}
                value={imageForm.altText}
                onChange={(value) =>
                  setImageForm((prev) => ({ ...prev, altText: value }))
                }
              />
              <Input
                id="image-text"
                label="Image text"
                help="Shown with the image. Up to 250 characters"
                required={false}
                maxLength={250}
                value={imageForm.imageText}
                onChange={(value) =>
                  setImageForm((prev) => ({ ...prev, imageText: value }))
                }
              />
              <Checkbox
                id="image-primary"
                describedBy="image-primary-help"
                label="Make this the primary image"
                checked={imageForm.primary}
                onChange={(checked) =>
                  setImageForm((prev) => ({ ...prev, primary: checked }))
                }
              >
                <InfoTip
                  id="image-primary-help"
                  text="The first image of a room type is always made primary"
                  label="More about: Make this the primary image"
                />
              </Checkbox>
              <div className={styles.edit__actions}>
                <Button text="Upload image" />
              </div>
            </Form>
          </div>
        )}
      </section>

      <section className={styles.section} aria-labelledby="variants-title">
        <h2 id="variants-title" className={styles.section__title}>
          Variants
        </h2>
        <div className={styles.section__content}>
          <div className={styles.variants__actions}>
            {variants === null && (
              <Button
                secondary
                type="button"
                text="Show variants"
                onClick={handleGetVariants}
              />
            )}
            {canEdit && (
              <Button
                type="button"
                text="Create new variant"
                onClick={handleNavigateNewVariant}
              />
            )}
          </div>

          {variants !== null &&
            (variants.length > 0 ? (
              <ul className={styles.variants}>
                {variants.map((variant) => (
                  <li key={variant.variantId} className={styles.variants__item}>
                    <button
                    className={styles.variants__button}
                    onClick={() =>{ navigate(`/staff/room-types/${roomTypeID}/variants/${variant.variantId}`)}}
                      aria-label={`Naviate to variant ${variant.name} to edit`}
                    >
                      <span className={styles.variants__name}>
                        {variant.name}
                      </span>
                      <StatusChip
                        status={variant.active ? "success" : "neutral"}
                        text={variant.active ? "Active" : "Inactive"}
                      />
                    </button>
                  </li>
                ))}
              </ul>
            ) : (
              <p className={styles.section__empty}>
                This room type has no variants.
              </p>
            ))}
        </div>
      </section>

      {primaryTarget && (
        <PopUpWindow
          size="m"
          labelledBy="primary-title"
          describedBy="primary-text"
          onExit={() => setPrimaryTarget(null)}
        >
          <div className={styles.confirm}>
            <h2 id="primary-title" className={styles.confirm__title}>
              Make this the primary image?
            </h2>
            <img
              src={primaryTarget.filePath}
              alt={primaryTarget.altText}
              className={styles.confirm__img}
            />
            <p id="primary-text" className={styles.confirm__text}>
              Guests see the primary image when room types are listed. It
              replaces the current primary image.
            </p>
            <div className={styles.confirm__actions}>
              <Button
                type="button"
                text="Set as primary"
                onClick={() => handleSetPrimaryImage(primaryTarget.imageId)}
              />
              <Button
                secondary
                type="button"
                text="Cancel"
                onClick={() => setPrimaryTarget(null)}
              />
            </div>
          </div>
        </PopUpWindow>
      )}

      {showBedPopUp && (
        <PopUpWindow
          size="m"
          labelledBy="bed-popup-title"
          onExit={() => setShowBedPopUp(false)}
        >
          <div className={styles.adder}>
            <h2 id="bed-popup-title" className={styles.adder__title}>
              Add a bed to {room.name}
            </h2>
            {isFetchingOptions ? (
              <Loading text="Loading bed types" />
            ) : (
              <>
                {selectableBeds.length > 0 ? (
                  <Form onSubmit={handleAddBed}>
                    <div className={styles.edit__fields}>
                      <Select
                        id="bed-select"
                        label="Bed type"
                        placeholder="Choose a bed type"
                        value={bedForm.bedID}
                        onChange={(value) =>
                          setBedForm((prev) => ({ ...prev, bedID: value }))
                        }
                      >
                        {selectableBeds.map((bed) => (
                          <option key={bed.bedId} value={bed.bedId}>
                            {bed.name}
                          </option>
                        ))}
                      </Select>
                      <Input
                        id="bed-amount"
                        type="number"
                        label="Amount"
                        help="1 to 4"
                        width="s"
                        inputMode="numeric"
                        minValue={1}
                        maxValue={4}
                        value={bedForm.amount}
                        onChange={(value) =>
                          setBedForm((prev) => ({ ...prev, amount: value }))
                        }
                      />
                    </div>
                    {selectedBed && (
                      <dl className={styles.info} aria-live="polite">
                        <div className={styles.info__row}>
                          <dt>Size</dt>
                          <dd>
                            {selectedBed.width} × {selectedBed.height}
                          </dd>
                        </div>
                        <div className={styles.info__row}>
                          <dt>Capacity</dt>
                          <dd>
                            {selectedBed.capacity}{" "}
                            {selectedBed.capacity === 1 ? "person" : "people"}
                          </dd>
                        </div>
                      </dl>
                    )}
                    <div className={styles.edit__actions}>
                      <Button text="Add bed" />
                    </div>
                  </Form>
                ) : (
                  <p className={styles.section__empty}>
                    Every bed type is already in this room type.
                  </p>
                )}
                <section
                  className={styles.current}
                  aria-labelledby="bed-current-title"
                >
                  <h3 id="bed-current-title" className={styles.current__title}>
                    Beds in this room type
                  </h3>
                  {room.beds.length > 0 ? (
                    <ul className={styles.list}>
                      {room.beds.map((bed) => (
                        <li key={bed.name} className={styles.list__item}>
                          <span className={styles.list__name}>
                            {bed.amount} × {bed.name}
                          </span>
                          <span className={styles.list__detail}>
                            {bed.width} × {bed.height}, capacity {bed.capacity}
                          </span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className={styles.section__empty}>
                      This room type has no beds.
                    </p>
                  )}
                </section>
              </>
            )}
          </div>
        </PopUpWindow>
      )}

      {showExtraPopUp && (
        <PopUpWindow
          size="m"
          labelledBy="extra-popup-title"
          onExit={() => setShowExtraPopUp(false)}
        >
          <div className={styles.adder}>
            <h2 id="extra-popup-title" className={styles.adder__title}>
              Add an extra to {room.name}
            </h2>
            {isFetchingOptions ? (
              <Loading text="Loading extras" />
            ) : (
              <>
                {selectableExtras.length > 0 ? (
                  <Form onSubmit={handleAddExtra}>
                    <div className={styles.edit__fields}>
                      <Select
                        id="extra-select"
                        label="Extra"
                        placeholder="Choose an extra"
                        value={extraForm.extraID}
                        onChange={(value) =>
                          setExtraForm((prev) => ({ ...prev, extraID: value }))
                        }
                      >
                        {selectableExtras.map((category) => (
                          <optgroup
                            key={category.categoryId}
                            label={category.category}
                          >
                            {category.extras.map((extra) => (
                              <option key={extra.extraId} value={extra.extraId}>
                                {extra.name}
                              </option>
                            ))}
                          </optgroup>
                        ))}
                      </Select>
                      <Input
                        id="extra-amount"
                        type="number"
                        label="Amount"
                        width="s"
                        inputMode="numeric"
                        minValue={1}
                        value={extraForm.amount}
                        onChange={(value) =>
                          setExtraForm((prev) => ({ ...prev, amount: value }))
                        }
                      />
                    </div>
                    {selectedExtra && (
                      <dl className={styles.info} aria-live="polite">
                        <div className={styles.info__row}>
                          <dt>Category</dt>
                          <dd>{selectedCategory.category}</dd>
                        </div>
                        <div className={styles.info__row}>
                          <dt>Price</dt>
                          <dd>
                            {selectedExtra.price} USD{" "}
                            {selectedExtra.isPriceFixed
                              ? "per stay"
                              : "per night"}
                          </dd>
                        </div>
                        <div className={styles.info__row}>
                          <dt>Guests can add it</dt>
                          <dd>{selectedExtra.addonPossible ? "Yes" : "No"}</dd>
                        </div>
                      </dl>
                    )}
                    <Checkbox
                      id="extra-show-amount"
                      describedBy="extra-show-amount-help"
                      label="Show the amount to guests"
                      checked={extraForm.showAmount}
                      onChange={(checked) =>
                        setExtraForm((prev) => ({
                          ...prev,
                          showAmount: checked,
                        }))
                      }
                    >
                      <InfoTip
                        id="extra-show-amount-help"
                        text={'For example "2 × Breakfast" instead of "Breakfast"'}
                        label="More about: Show the amount to guests"
                      />
                    </Checkbox>
                    <div className={styles.edit__actions}>
                      <Button text="Add extra" />
                    </div>
                  </Form>
                ) : (
                  <p className={styles.section__empty}>
                    Every extra is already included in this room type.
                  </p>
                )}
                <section
                  className={styles.current}
                  aria-labelledby="extra-current-title"
                >
                  <h3
                    id="extra-current-title"
                    className={styles.current__title}
                  >
                    Extras in this room type
                  </h3>
                  {room.includes.length > 0 ? (
                    <ul className={styles.list}>
                      {room.includes.map((extra) => (
                        <li key={extra.extraId} className={styles.list__item}>
                          <span className={styles.list__name}>
                            {extra.amount !== null && `${extra.amount} × `}
                            {extra.name}
                          </span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className={styles.section__empty}>
                      This room type includes no extras.
                    </p>
                  )}
                </section>
              </>
            )}
          </div>
        </PopUpWindow>
      )}
    </article>
  );
}
