import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import Home from "../pages/Home/Home";
import RoomTypesPage from "../pages/RoomTypesPage/RoomTypesPage";
import CustomerSearchResults from "../pages/CustomerSearchResults/CustomerSearchResults";
import UserViewRoomType from "../pages/UserViewRoomType/UserViewRoomType";

const publicRoutes = [
  {
    index: true,
    element: <Home />,
  },
  {
    path: "room-types",
    element: <RoomTypesPage />,
  },
  {
    path: "room-types/:roomTypeID",
    element: <UserViewRoomType />,
  },
  {
    path: "search",
    element: <CustomerSearchResults />,
  },
];

export default publicRoutes;
