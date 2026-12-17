export const fieldIds = {
  holderName: "card-name",
  number: "card-number",
  expiryMonth: "card-month",
  expiryYear: "card-year",
  cvc: "card-cvc",
};

export const fieldOrder = ["holderName", "number", "expiryMonth", "expiryYear", "cvc"];

export const onlyDigits = (value) => value.replace(/\D/g, "");

export const validateField = (field, card) => {
  const value = card[field];

  if (field === "holderName") {
    if (!value.trim()) return "Enter the name on the card";
    if (value.length > 100) return "The name can be at most 100 characters";
  }
  if (field === "number") {
    if (!value) return "Enter the card number";
    if (value.length < 12 || value.length > 19)
      return "The card number must be 12 to 19 digits";
  }
  if (field === "expiryMonth") {
    const month = Number(value);
    if (!value) return "Enter the expiry month";
    if (month < 1 || month > 12) return "The expiry month must be between 1 and 12";
  }
  if (field === "expiryYear") {
    if (!value) return "Enter the expiry year";
    if (value.length !== 4) return "Enter the expiry year with four digits, for example 2028";

    const month = Number(card.expiryMonth);
    if (month >= 1 && month <= 12) {
      const now = new Date();
      const expiry = Number(value) * 12 + month;
      const current = now.getFullYear() * 12 + now.getMonth() + 1;
      if (expiry < current) return "The card has expired. Use another card";
    }
  }
  if (field === "cvc") {
    if (!value) return "Enter the security code";
    if (value.length < 3 || value.length > 4)
      return "The security code must be 3 or 4 digits";
  }
  return null;
};

export const serverFieldKey = (field = "") => {
  const key = field.split(".").pop();
  if (key === "notExpired") return "expiryYear";
  return fieldIds[key] ? key : null;
};
