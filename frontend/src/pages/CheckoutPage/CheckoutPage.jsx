import { useEffect, useRef, useState } from "react";
import { Link, useNavigate } from "react-router";
import { useCart } from "../../contexts/CartContext";
import { useAuth } from "../../contexts/AuthContext";
import api from "../../services/callService";
import styles from "./CheckoutPage.module.css";
import LoadingPage from "../LoadingPage/LoadingPage";
import Button from "../../components/Button/Button";
import Input from "../../components/Input/Input";
import Form from "../../components/Form/Form";
import Alert from "../../components/Alert/Alert";
import ErrorSummary from "../../components/ErrorSummary/ErrorSummary";
import {
  fieldIds,
  fieldOrder,
  onlyDigits,
  validateField,
  serverFieldKey,
} from "./checkoutForm";

export default function CheckoutPage() {
  const { accessToken } = useAuth();
  const { shoppingCart, isFetchingCart, getCart } = useCart();
  const navigate = useNavigate();
  const summaryRef = useRef(null);

  const [card, setCard] = useState({
    holderName: "",
    number: "",
    expiryMonth: "",
    expiryYear: "",
    cvc: "",
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [showSummary, setShowSummary] = useState(false);
  const [payErr, setPayErr] = useState(null);
  const [isPaying, setIsPaying] = useState(false);
  const [now, setNow] = useState(() => Date.now());

  const expiresAt = shoppingCart?.expiresAt;
  const items = shoppingCart?.items?.filter((item) => !item.cancelled) ?? [];
  const currency = shoppingCart?.currency;
  const hasExpired = Boolean(expiresAt) && new Date(expiresAt).getTime() <= now;

  useEffect(() => {
    if (!expiresAt) return;
    const interval = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(interval);
  }, [expiresAt]);

  useEffect(() => {
    if (showSummary) summaryRef.current?.focus();
  }, [showSummary, fieldErrors]);

  const handleChange = (field, value) => {
    const nextValue = field === "holderName" ? value : onlyDigits(value);
    setCard((prev) => ({ ...prev, [field]: nextValue }));
  };

  const handleBlur = (field) => {
    if (!card[field]) return;
    setFieldErrors((prev) => ({ ...prev, [field]: validateField(field, card) }));
  };

  const formatStay = (from, nights) => {
    const start = new Date(from);
    const end = new Date(from);
    end.setDate(end.getDate() + nights);

    const options = { weekday: "short", day: "numeric", month: "short" };
    return `${start.toLocaleDateString(undefined, options)} – ${end.toLocaleDateString(undefined, options)}`;
  };

  const formatTime = (date) => {
    return new Date(date).toLocaleString(undefined, {
      weekday: "short",
      day: "numeric",
      month: "short",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const handleServerError = async (res) => {
    if (res.type === "Validation" && res.errors?.length) {
      const errors = {};
      const general = [];
      res.errors.forEach((error) => {
        const key = serverFieldKey(error.field);
        if (key) errors[key] = error.message;
        else general.push(error.message);
      });
      setFieldErrors(errors);
      setShowSummary(Object.keys(errors).length > 0);
      if (general.length) setPayErr(general.join(" "));
      return;
    }

    if (res.type === "Not found") {
      setPayErr("Your cart is empty or has expired, so nothing was paid.");
      await getCart();
      return;
    }

    if (res.type === "Conflict") {
      setPayErr("This booking is already being completed. Check My bookings before trying again.");
      return;
    }

    setPayErr(
      res.error ??
        "The card was declined. Check the details or use another card. Nothing was charged.",
    );
  };

  const handleConfirmBooking = async () => {
    if (isPaying || hasExpired) return;

    const errors = {};
    fieldOrder.forEach((field) => {
      const message = validateField(field, card);
      if (message) errors[field] = message;
    });

    setFieldErrors(errors);
    setPayErr(null);

    if (Object.keys(errors).length > 0) {
      setShowSummary(true);
      return;
    }

    setShowSummary(false);
    setIsPaying(true);

    const data = {
      card: {
        number: card.number,
        expiryMonth: Number(card.expiryMonth),
        expiryYear: Number(card.expiryYear),
        cvc: card.cvc,
        holderName: card.holderName.trim(),
      },
    };

    const res = await api.booking.confirm(accessToken, data);

    setIsPaying(false);

    if (!res.ok) {
      await handleServerError(res);
      return;
    }

    const bookingId = res.data?.booking?.bookingId;
    await getCart();
    navigate(bookingId ? `/my-bookings/${bookingId}` : "/my-bookings");
  };

  if (isFetchingCart && !shoppingCart) {
    return <LoadingPage text="Loading your cart" />;
  }

  if (!shoppingCart || items.length === 0) {
    return (
      <section className={styles.empty} aria-labelledby="checkout-title">
        <h1 id="checkout-title" className={styles.empty__title}>
          There is nothing to pay for
        </h1>
        <p className={styles.empty__text}>
          Your cart is empty, so there is no booking to complete. Add rooms
          while searching, then come back to check out.
        </p>
        <Link to="/" className={styles.link}>
          Search for rooms
        </Link>
      </section>
    );
  }

  const summaryErrors = fieldOrder
    .filter((field) => fieldErrors[field])
    .map((field) => ({ id: fieldIds[field], message: fieldErrors[field] }));

  return (
    <article className={styles.checkout} aria-labelledby="checkout-title">
      <header className={styles.checkout__header}>
        <Link to="/cart" className={styles.link}>
          Back to cart
        </Link>
        <h1 id="checkout-title" className={styles.checkout__title}>
          Checkout
        </h1>
      </header>

      <div className={styles.checkout__layout}>
        <aside className={styles.summary} aria-labelledby="summary-title">
          <h2 id="summary-title" className={styles.summary__title}>
            Your booking
          </h2>

          <ul className={styles.summary__list}>
            {items.map((item) => {
              const extras =
                item.extras?.filter((extra) => !extra.cancelled) ?? [];

              return (
                <li key={item.itemId} className={styles.room}>
                  <p className={styles.room__title}>{item.roomType}</p>
                  {item.variant && (
                    <p className={styles.room__variant}>{item.variant}</p>
                  )}
                  <p className={styles.room__stay}>
                    {formatStay(item.from, item.nights)} · {item.nights}{" "}
                    {item.nights === 1 ? "night" : "nights"} · {item.guests}{" "}
                    {item.guests === 1 ? "guest" : "guests"}
                  </p>

                  <dl className={styles.prices}>
                    <div className={styles.prices__row}>
                      <dt>Room</dt>
                      <dd>
                        {item.total} {currency}
                      </dd>
                    </div>
                    {extras.map((extra) => {
                      return (
                        <div key={extra.extraId} className={styles.prices__row}>
                          <dt>
                            {extra.name}
                            {extra.amount > 1 && ` × ${extra.amount}`}
                          </dt>
                          <dd>
                            {extra.total} {currency}
                          </dd>
                        </div>
                      );
                    })}
                  </dl>
                </li>
              );
            })}
          </ul>

          <dl className={styles.total}>
            <dt>Total to pay</dt>
            <dd aria-live="polite">
              {shoppingCart.total} {currency}
            </dd>
          </dl>
        </aside>

        <section className={styles.payment} aria-labelledby="payment-title">
          <h2 id="payment-title" className={styles.payment__title}>
            Payment
          </h2>

          {hasExpired ? (
            <div className={styles.payment__expired}>
              <Alert status="danger">
                Your rooms are no longer held, so payment is not possible.
              </Alert>
              <Link to="/cart" className={styles.link}>
                Back to cart
              </Link>
            </div>
          ) : (
            <Form
              noValidate
              isLoading={isPaying}
              onSubmit={handleConfirmBooking}
            >
              {expiresAt && (
                <p className={styles.form__hold}>
                  Your rooms are held until{" "}
                  <time dateTime={expiresAt}>{formatTime(expiresAt)}</time>.
                </p>
              )}

              {showSummary && summaryErrors.length > 0 && (
                <ErrorSummary
                  ref={summaryRef}
                  title="Check the card details"
                  errors={summaryErrors}
                />
              )}

              {payErr && <Alert status="danger">{payErr}</Alert>}

              <Input
                id={fieldIds.holderName}
                label="Name on card"
                value={card.holderName}
                autoComplete="cc-name"
                minLength={1}
                maxLength={100}
                errMsg={fieldErrors.holderName}
                onChange={(value) => handleChange("holderName", value)}
                onBlur={() => handleBlur("holderName")}
              />

              <Input
                id={fieldIds.number}
                label="Card number"
                help="12 to 19 digits, without spaces"
                value={card.number}
                width="m"
                inputMode="numeric"
                autoComplete="cc-number"
                minLength={12}
                maxLength={19}
                errMsg={fieldErrors.number}
                onChange={(value) => handleChange("number", value)}
                onBlur={() => handleBlur("number")}
              />

              <fieldset className={styles.form__group}>
                <legend className={styles.form__legend}>Expiry date</legend>
                <div className={styles.form__row}>
                  <Input
                    id={fieldIds.expiryMonth}
                    label="Month"
                    help="For example 08"
                    value={card.expiryMonth}
                    width="s"
                    inputMode="numeric"
                    autoComplete="cc-exp-month"
                    minLength={1}
                    maxLength={2}
                    errMsg={fieldErrors.expiryMonth}
                    onChange={(value) => handleChange("expiryMonth", value)}
                    onBlur={() => handleBlur("expiryMonth")}
                  />
                  <Input
                    id={fieldIds.expiryYear}
                    label="Year"
                    help="For example 2028"
                    value={card.expiryYear}
                    width="s"
                    inputMode="numeric"
                    autoComplete="cc-exp-year"
                    minLength={4}
                    maxLength={4}
                    errMsg={fieldErrors.expiryYear}
                    onChange={(value) => handleChange("expiryYear", value)}
                    onBlur={() => handleBlur("expiryYear")}
                  />
                </div>
              </fieldset>

              <Input
                id={fieldIds.cvc}
                label="Security code"
                help="The 3 or 4 digits on the back of the card"
                value={card.cvc}
                width="s"
                inputMode="numeric"
                autoComplete="cc-csc"
                minLength={3}
                maxLength={4}
                errMsg={fieldErrors.cvc}
                onChange={(value) => handleChange("cvc", value)}
                onBlur={() => handleBlur("cvc")}
              />

              <div className={styles.form__actions}>
                <Button
                  success
                  size="l"
                  type="submit"
                  text={
                    isPaying
                      ? "Paying…"
                      : `Confirm and pay ${shoppingCart.total} ${currency}`
                  }
                />
              </div>
            </Form>
          )}
        </section>
      </div>
    </article>
  );
}
