import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import CustomerPage from "../pages/CustomerPage/CustomerPage";
import CustomerBookings from "../pages/CustomerBookings/CustomerBookings";
import CustomerSingleBooking from "../pages/CustomerSingleBooking/CustomerSingleBooking";
import CustomerBookingItem from "../pages/CustomerBookingItem/CustomerBookingItem";
import UserViewRoomType from "../pages/UserViewRoomType/UserViewRoomType";
import CartPage from "../pages/CartPage/CartPage";
import CheckoutPage from "../pages/CheckoutPage/CheckoutPage";

const customerRoutes = [
  {
    path: "customer",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.customer}
        page={<CustomerPage />}
      />
    ),
  },
  {
    path: "my-bookings",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.customer}
        page={<CustomerBookings />}
      />
    ),
  },
  {
    path: "my-bookings/:bookingID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.customer}
        page={<CustomerSingleBooking />}
      />
    ),
  },
  {
    path: "my-bookings/:bookingID/items/:itemID",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.customer}
        page={<CustomerBookingItem />}
      />
    ),
  },
  {
    path: "cart",
    element: (
      <ProtectedPaths.permission
        allow={Permissions.customer}
        page={<CartPage />}
      />
    ),
  },
  {
    path: "checkout",
    element: (
        <ProtectedPaths.permission allow={Permissions.customer}
        page={<CheckoutPage />} />
    )
  }
];

export default customerRoutes;
