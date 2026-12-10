import {
  createBrowserRouter,
  Navigate,
  Outlet,
  useLocation,
} from "react-router";
import Home from "../pages/Home/Home";
import SignIn from "../pages/SignIn/SignIn";
import { auth, useAuth } from "../contexts/AuthContext";
import LoadingPage from "../pages/LoadingPage/LoadingPage";

const navigateHome = (location) => {
  return <Navigate to="/" replace state={{ from: location }} />;
};

const ProtectedSignedOutPaths = () => {
  const { accessToken, isFetchingToken } = useAuth();
  const location = useLocation();

  if (isFetchingToken) return <LoadingPage />;
  if (accessToken) return navigateHome(location);
  return <Outlet />;
};

const ProtectedSignedInPaths = () => {
  const { accessToken, isFetchingToken } = useAuth();
  const location = useLocation();

  if (isFetchingToken) return <LoadingPage />;
  if (!accessToken) return <SignIn />;
  return <Outlet />;
};

const ProtectedPermissionPaths = ({ allow, page }) => {
  const { accessToken, permissionLevel, isFetchingToken } = useAuth();
  const location = useLocation();

  if (isFetchingToken) return <LoadingPage />;
  if (!accessToken) return <SignIn />;
  if (allow.includes(permissionLevel)) return page;

  return navigateHome(location);
};

const ProtectedPaths = {
    permission: ProtectedPermissionPaths,
    signedIn: ProtectedSignedInPaths,
    signedOut: ProtectedSignedOutPaths
}

export default ProtectedPaths;