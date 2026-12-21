import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router";
import { useAuth } from "../../contexts/AuthContext";
import styles from "./StaffNewVariantPage.module.css";
import api from "../../services/callService";
import LoadingPage from "../LoadingPage/LoadingPage";
import ErrorPage from "../ErrorPage/ErrorPage";
import Button from "../../components/Button/Button";
import LinkButton from "../../components/LinkButton/LinkButton";
import Form from "../../components/Form/Form";
import Input from "../../components/Input/Input";
import Checkbox from "../../components/Checkbox/Checkbox";
import InfoTip from "../../components/InfoTip/InfoTip";
import { emptyVariantForm } from "./fieldDefaults.js";

export default function StaffNewVariantPage() {
  const { accessToken, isFetchingToken } = useAuth();
  const { roomTypeID } = useParams();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(true);
  const [loadingText, setLoadingText] = useState("Loading room type");
  const [err, setErr] = useState(null);
  const [room, setRoom] = useState(null);
  const [variantForm, setVariantForm] = useState(emptyVariantForm);

  const handleSetLoadingText = (text) => {
    setLoadingText(text);
    setIsLoading(true);
  };

  const handleGetRoomInfo = async () => {
    const res = await api.inventory.singleRoomType(roomTypeID);

    setIsLoading(false);
    if (!res.ok) {
      setErr(res);
      return;
    }

    setRoom(res.data.room);
  };

  const handleCreateVariant = async () => {
    handleSetLoadingText("Creating variant");

    const data = {
      variantName: variantForm.variantName.trim(),
      extraPrice: Number(variantForm.extraPrice),
      isActive: variantForm.isActive,
      isPriceFixed: variantForm.isPriceFixed,
    };
    const res = await api.inventory.createNewVariant(
      accessToken,
      roomTypeID,
      data,
    );

    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    navigate(`/staff/room-types/${roomTypeID}/variants/${res.data.variantId}`);
  };

  useEffect(() => {
    if (!isFetchingToken) handleGetRoomInfo();
  }, [isFetchingToken]);

  if (isFetchingToken || isLoading) return <LoadingPage text={loadingText} />;

  if (err) return <ErrorPage errorResponse={err} />;

  return (
    <div className={styles.page}>
      <h1 className={styles.page__title}>New variant of {room.name}</h1>

      <Form onSubmit={handleCreateVariant}>
        <div className={styles.columns}>
          <div className={styles.fields}>
            <Input
              id="variant-name"
              label="New variant name"
              placeholder="For example: With breakfast"
              minLength={3}
              maxLength={50}
              value={variantForm.variantName}
              onChange={(value) =>
                setVariantForm((prev) => ({ ...prev, variantName: value }))
              }
            />

            <div className={styles.price}>
              <Input
                id="variant-price"
                type="number"
                label="Additional price in USD"
                inputMode="numeric"
                minValue={0}
                maxValue={10000}
                value={variantForm.extraPrice}
                onChange={(value) =>
                  setVariantForm((prev) => ({ ...prev, extraPrice: value }))
                }
              />
              <p className={styles.price__current}>
                The room type's price per night is {room.price} USD.
              </p>
            </div>

            <Checkbox
              id="variant-fixed"
              describedBy="variant-fixed-help"
              label="Charge the additional price once per stay"
              checked={variantForm.isPriceFixed}
              onChange={(checked) =>
                setVariantForm((prev) => ({ ...prev, isPriceFixed: checked }))
              }
            >
              <InfoTip
                id="variant-fixed-help"
                text="Otherwise it is charged for every night"
                label="More about: Charge the additional price once per stay"
              />
            </Checkbox>
            <Checkbox
              id="variant-active"
              describedBy="variant-active-help"
              label="Active"
              checked={variantForm.isActive}
              onChange={(checked) =>
                setVariantForm((prev) => ({ ...prev, isActive: checked }))
              }
            >
              <InfoTip
                id="variant-active-help"
                text="Inactive variants are not offered to guests"
                label="More about: Active"
              />
            </Checkbox>
          </div>

          <section className={styles.room} aria-labelledby="room-title">
            <h2 id="room-title" className={styles.room__title}>
              Beds in the room type
            </h2>
            <p className={styles.room__capacity}>
              Capacity: {room.capacity}{" "}
              {room.capacity === 1 ? "guest" : "guests"}
            </p>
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
              <p className={styles.room__capacity}>
                This room type has no beds.
              </p>
            )}
          </section>
        </div>

        <div className={styles.actions}>
          <Button text="Create variant" />
          <LinkButton
            secondary
            to={`/staff/room-types/${roomTypeID}`}
            text="Cancel"
          />
        </div>
      </Form>
    </div>
  );
}
