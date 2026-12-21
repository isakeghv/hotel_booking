import { useEffect, useState } from "react";
import { useParams } from "react-router";
import { useAuth } from "../../contexts/AuthContext";
import styles from "./StaffViewVariant.module.css";
import api from "../../services/callService";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import Button from "../../components/Button/Button";
import LinkButton from "../../components/LinkButton/LinkButton";
import Form from "../../components/Form/Form";
import Input from "../../components/Input/Input";
import Select from "../../components/Select/Select";
import Checkbox from "../../components/Checkbox/Checkbox";
import InfoTip from "../../components/InfoTip/InfoTip";
import { emptyExtraForm } from "./fieldDefaults.js";

export default function StaffViewVariant() {
  const { accessToken, isFetchingToken } = useAuth();
  const { roomTypeID, variantID } = useParams();
  const [isLoading, setIsLoading] = useState(true);
  const [loadingText, setLoadingText] = useState("Loading variant");
  const [err, setErr] = useState(null);
  const [room, setRoom] = useState(null);
  const [variant, setVariant] = useState(null);
  const [extraCategories, setExtraCategories] = useState([]);
  const [extraForm, setExtraForm] = useState(emptyExtraForm);

  const handleSetLoadingText = (text) => {
    setLoadingText(text);
    setIsLoading(true);
  };

  const handleGetRoomInfo = async () => {
    const res = await api.inventory.singleRoomType(roomTypeID);

    if (!res.ok) {
      setErr(res);
      return;
    }

    setRoom(res.data.room);
  };

  const handleGetVariant = async () => {
    const res = await api.inventory.singleVariant(
      accessToken,
      roomTypeID,
      variantID,
    );

    if (!res.ok) {
      setErr(res);
      return;
    }

    setVariant(res.data.variant);
  };

  const handleGetExtrasList = async () => {
    const res = await api.inventory.getNewVariantExtras(accessToken, variantID);

    if (!res.ok) {
      setErr(res);
      return;
    }

    setExtraCategories(res.data.extras);
  };

  const handleLoadPage = async () => {
    await Promise.all([
      handleGetRoomInfo(),
      handleGetVariant(),
      handleGetExtrasList(),
    ]);
    setIsLoading(false);
  };

  const handleAddExtra = async () => {
    handleSetLoadingText(`Adding ${selectedExtra?.name ?? "extra"}`);

    const data = {
      amount: Number(extraForm.amount),
      showAmount: extraForm.showAmount,
    };
    const res = await api.inventory.addExtraToVariant(
      accessToken,
      variantID,
      extraForm.extraID,
      data,
    );
    setExtraForm(emptyExtraForm);

    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setLoadingText("Loading updated variant");
    await Promise.all([handleGetVariant(), handleGetExtrasList()]);
    setIsLoading(false);
  };

  useEffect(() => {
    if (!isFetchingToken) handleLoadPage();
  }, [isFetchingToken, roomTypeID, variantID]);

  if (isFetchingToken || isLoading) return <LoadingPage text={loadingText} />;

  if (err) return <ErrorPage errorResponse={err} />;

  const selectedCategory = extraCategories.find((category) =>
    category.extras.some((extra) => extra.extraId === extraForm.extraID),
  );
  const selectedExtra = selectedCategory?.extras.find(
    (extra) => extra.extraId === extraForm.extraID,
  );

  return (
    <div className={styles.page}>
      <h1 className={styles.page__title}>{variant.name}</h1>

      <div className={styles.page__main}>
        {extraCategories.length > 0 ? (
          <Form onSubmit={handleAddExtra}>
            <h2 className={styles.form__title}>
              Include something in this variant
            </h2>
            <div className={styles.form__row}>
              <Select
                id="extra-select"
                label="Item to include"
                placeholder="Choose an item"
                value={extraForm.extraID}
                onChange={(value) =>
                  setExtraForm((prev) => ({ ...prev, extraID: value }))
                }
              >
                {extraCategories.map((category) => (
                  <optgroup key={category.categoryId} label={category.category}>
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
                inputMode="numeric"
                minValue={1}
                maxValue={10}
                value={extraForm.amount}
                onChange={(value) =>
                  setExtraForm((prev) => ({ ...prev, amount: value }))
                }
              />
            </div>
            {selectedExtra && (
              <p className={styles.form__info} aria-live="polite">
                {selectedExtra.name} is in the category{" "}
                {selectedCategory.category}.{" "}
                {selectedExtra.addonPossible
                  ? "Guests can also buy it separately."
                  : "Guests cannot buy it separately."}
              </p>
            )}
            <Checkbox
              id="extra-show-amount"
              describedBy="extra-show-amount-help"
              label="Show the amount to guests"
              checked={extraForm.showAmount}
              onChange={(checked) =>
                setExtraForm((prev) => ({ ...prev, showAmount: checked }))
              }
            >
              <InfoTip
                id="extra-show-amount-help"
                text={'For example "2 × Breakfast" instead of "Breakfast"'}
                label="More about: Show the amount to guests"
              />
            </Checkbox>
            <div className={styles.form__actions}>
              <Button text="Add extra" />
            </div>
          </Form>
        ) : (
          <p className={styles.panel__text}>
            There are no more extras that can be added to this variant.
          </p>
        )}
      </div>

      <section
        className={`${styles.panel} ${styles.page__aside}`}
        aria-labelledby="room-title"
      >
        <h2 id="room-title" className={styles.panel__title}>
          {room.name}
        </h2>
        <p className={styles.panel__text}>
          Price per night: {room.price} USD
        </p>
        <p className={styles.panel__text}>
          Capacity: {room.capacity} {room.capacity === 1 ? "guest" : "guests"}
        </p>
        <section className={styles.group} aria-labelledby="beds-title">
          <h3 id="beds-title" className={styles.group__title}>
            Beds
          </h3>
          {room.beds.length > 0 ? (
            <ul className={styles.list}>
              {room.beds.map((bed) => (
                <li key={bed.name} className={styles.list__item}>
                  {bed.amount} × {bed.name}, {bed.width} × {bed.height},
                  capacity {bed.capacity}
                </li>
              ))}
            </ul>
          ) : (
            <p className={styles.panel__text}>This room type has no beds.</p>
          )}
        </section>
        <div className={styles.panel__actions}>
          <LinkButton
            secondary
            to={`/staff/room-types/${roomTypeID}`}
            text="Back to room type"
          />
        </div>
      </section>

      <section
        className={`${styles.panel} ${styles.page__included}`}
        aria-labelledby="included-title"
      >
        <h2 id="included-title" className={styles.panel__title}>
          Included
        </h2>
        <div className={styles.panel__columns}>
          <section className={styles.group} aria-labelledby="in-variant-title">
            <h3 id="in-variant-title" className={styles.group__title}>
              In variant
            </h3>
            {variant.includes.length > 0 ? (
              <ul className={styles.list}>
                {variant.includes.map((extra) => (
                  <li key={extra.extraId} className={styles.list__item}>
                    {extra.amount} × {extra.name}
                  </li>
                ))}
              </ul>
            ) : (
              <p className={styles.panel__text}>
                This variant includes no extras yet.
              </p>
            )}
          </section>
          <section
            className={styles.group}
            aria-labelledby="in-room-type-title"
          >
            <h3 id="in-room-type-title" className={styles.group__title}>
              In room type
            </h3>
            {room.includes.length > 0 ? (
              <ul className={styles.list}>
                {room.includes.map((extra) => (
                  <li key={extra.extraId} className={styles.list__item}>
                    {extra.amount !== null && `${extra.amount} × `}
                    {extra.name}
                  </li>
                ))}
              </ul>
            ) : (
              <p className={styles.panel__text}>
                This room type includes no extras.
              </p>
            )}
          </section>
        </div>
      </section>
    </div>
  );
}
