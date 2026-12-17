const paths = {
  success: <path d="M5 12.5l4.5 4.5L19 7.5" />,
  danger: <path d="M7 7l10 10M17 7L7 17" />,
  warning: <path d="M12 4l9 16H3zM12 10v4M12 17.5v.5" />,
  info: <path d="M12 11v6M12 7.5v.5" />,
  neutral: <path d="M6 12h12" />,
};

export default function StatusIcon({ status = "info", className }) {
  return (
    <svg
      className={className}
      viewBox="0 0 24 24"
      aria-hidden="true"
      focusable="false"
      fill="none"
      stroke="currentColor"
      strokeWidth="2.5"
      strokeLinecap="round"
      strokeLinejoin="round"
    >
      {paths[status] ?? paths.info}
    </svg>
  );
}
