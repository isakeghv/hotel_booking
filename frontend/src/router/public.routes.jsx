import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import EmployeePage from "../pages/EmployeePage/EmployeePage";
import Home from "../pages/Home/Home";
import UserRoomTypePage from "../pages/UserRoomTypePage/UserRoomTypePage";
import UserRoomTypesPage from "../pages/UserRoomTypesPage/UserRoomTypesPage";
import CustomerSearchResults from "../pages/CustomerSearchResults/CustomerSearchResults";
import UserViewRoomType from "../pages/UserViewRoomType/UserViewRoomType";

const publicRoutes = [
  {
    index: true,
    element: <Home />,
  },
  {
    path: "room-types",
    element: <UserRoomTypesPage />,
  },
  {
    path: "room-types/:roomTypeID",
    element: <UserRoomTypePage />,
  },
  {
    path: "search",
    element: <CustomerSearchResults />,
  },
  {
    path: "roomtypes/:roomTypeID",
    element: <UserViewRoomType />
  },
];

export default publicRoutes;
