export const buttonVariant = ({
  secondary,
  success,
  warning,
  danger,
  info,
}) => {
  if (secondary) return "secondary";
  if (success) return "success";
  if (warning) return "warning";
  if (danger) return "danger";
  if (info) return "info";
  return "primary";
};
