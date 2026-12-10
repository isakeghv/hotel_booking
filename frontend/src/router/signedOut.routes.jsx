import { createBrowserRouter } from "react-router";
import ProtectedPaths from "./ProtectedPaths";
import Permissions from "./permissions";
import SignIn from "../pages/SignIn/SignIn";

const signedOutPaths = [
  {
    path: "signin",
    element: <ProtectedPaths.signedOut page={<SignIn />} />,
  },
];

export default signedOutPaths;
