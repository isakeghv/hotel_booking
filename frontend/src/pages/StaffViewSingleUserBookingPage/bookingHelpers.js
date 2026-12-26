const dayOptions = {
  weekday: "short",
  day: "numeric",
  month: "short",
  year: "numeric",
};

export const formatDay = (date) =>
  new Date(date).toLocaleDateString(undefined, dayOptions);

export const formatDateTime = (date) =>
  new Date(date).toLocaleString(undefined, {
    ...dayOptions,
    hour: "2-digit",
    minute: "2-digit",
  });

export const formatStay = (from, to) => `${formatDay(from)} – ${formatDay(to)}`;

export const formatNights = (nights) =>
  `${nights} ${nights === 1 ? "night" : "nights"}`;

export const formatPrice = (amount, currency) =>
  currency
    ? new Intl.NumberFormat(undefined, { style: "currency", currency }).format(
        amount,
      )
    : `${amount}`;

const toCapital = (name) =>
  name ? name.charAt(0).toUpperCase() + name.slice(1) : "";

export const fullName = (user) =>
  `${toCapital(user?.firstName)} ${toCapital(user?.lastName)}`.trim() ||
  "Unknown user";

export const hasStarted = (from) => new Date(from) <= new Date();

export const startsWithin48Hours = (from) =>
  (new Date(from) - new Date()) / (1000 * 60 * 60) < 48;

export const hasOwnStay = (item, booking) =>
  item?.from !== booking?.from || item?.to !== booking?.to;

export const itemStatus = (item) => {
  if (item?.cancelled) return { status: "danger", text: "Cancelled" };
  if (item?.checkedOut) return { status: "neutral", text: "Checked out" };
  if (item?.checkedIn) return { status: "info", text: "Checked in" };
  return { status: "success", text: "Upcoming" };
};
