import { useEffect, useState } from "react";
import styles from "./CustomerSearchResults.module.css";
import { useSearchParams, useNavigate } from "react-router";
import api from "../../services/callService";
import LoadingPage from "../LoadingPage/LoadingPage";
import CustomerSearchResultSlab from "../../components/CustomerSearchResultSlab/CustomerSearchResultSlab";
import Loading from "../../components/Loading/Loading";
import VariantPreviewSlab from "../../components/VariantPreviewSlab/VariantPreviewSlab";
import ErrorPage from "../ErrorPage/ErrorPage";
import { useAuth } from "../../contexts/AuthContext";
import { useCart } from "../../contexts/CartContext";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import AddonPicker from "../../components/AddonPicker/AddonPicker";

export default function CustomerSearchResults({}) {
  const { accessToken, permissionLevel } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const { shoppingCart, setShoppingCart } = useCart();
  const navigate = useNavigate();

  const rooms = searchParams.get("rooms");
  const guests = searchParams.get("guests");
  const from = searchParams.get("from");
  const to = searchParams.get("to");

  const [searchErr, setSearchErr] = useState(null);

  const [isLoading, setIsLoading] = useState("Searching options");
  const [isLoadingVariants, setIsLoadingVariants] = useState(null);
  const [variants, setVariants] = useState({});
  const [options, setOptions] = useState([]);
  const [selectionId, setSelectionId] = useState(null);
  const [addons, setAddons] = useState([]);
  const [addedAddonIds, setAddedAddonIds] = useState([]);
  const [savingAddonId, setSavingAddonId] = useState(null);
  const [addonErr, setAddonErr] = useState(null);

  const getAvailability = async () => {
    const res = await api.inventory.customerSearchAvailability(
      guests,
      rooms,
      from,
      to,
    );

    setIsLoading(null);

    if (!res.ok) {
      setSearchErr(res);
      return;
    }

    setOptions(res.data.roomTypes);
  };

  const handleVariantErr = (res) => {};

  const handleGetVariants = async (id) => {
    setIsLoadingVariants(id);
    if (!id) return;

    const res = await api.inventory.customerSearchVariants(id, rooms, from, to);

    if (!res.ok) {
      handleVariantErr(res);
      return;
    }

    setVariants((prev) => ({
      ...prev,
      [id]: [...(prev[id] ?? []), ...(res?.data?.variants?.variants ?? [])],
    }));
    setIsLoadingVariants(null);
  };

  const handleNavigateRoomType = async (id) => {
    navigate(`/roomtypes/${id}`);
  };

  useEffect(() => {
    setSearchErr(null);
    setIsLoading("Searching options");
    getAvailability();
    setVariants({});
  }, [searchParams]);

  const handleAddVariantToCart = async (id) => {
    setIsLoading("Updating options");

    const amount = Number(rooms);
    const data = { variantId: id, amount, from, to, guests };

    const res = await api.cart.addRoom(data, accessToken);

    setIsLoading(null);

    if (!res.ok) {
      setSearchErr(res);
      return;
    }

    setShoppingCart(res.data.cart);

    const availableAddons =
      res.data.addons?.filter((category) => category.extras?.length > 0) ?? [];

    if (availableAddons.length === 0) return;

    setAddonErr(null);
    setAddedAddonIds([]);
    setAddons(availableAddons);
    setSelectionId(res.data.selectionId);
  };

  const handleCloseAddons = () => {
    setSelectionId(null);
    setAddons([]);
    setAddedAddonIds([]);
    setAddonErr(null);
  };

  const handleAddAddon = async (extraId) => {
    if (savingAddonId) return;

    setSavingAddonId(extraId);
    setAddonErr(null);

    const res = await api.cart.addExtraInSearch(
      accessToken,
      selectionId,
      extraId,
    );

    setSavingAddonId(null);

    if (!res.ok) {
      setAddonErr("The add-on could not be added. Please try again.");
      return;
    }

    setShoppingCart(res.data.cart);
    setAddedAddonIds((prev) => [...prev, extraId]);
  };

  const selectionItems =
    shoppingCart?.items?.filter((item) => item.selectionId === selectionId) ??
    [];

  if (isLoading) {
    return <LoadingPage text={isLoading} />;
  }

  if (searchErr) {
    return <ErrorPage errorResponse={searchErr} />;
  }

  return (
    <div className={styles.container}>
      <section className={styles.results}>
        {options.map((option, i) => {
          return (
            <CustomerSearchResultSlab
              roomType={option}
              onClick={(id) => {
                if (!variants[option?.roomTypeId]) handleGetVariants(id);
              }}
              onNavigate={handleNavigateRoomType}
            >
              {isLoadingVariants == option.roomTypeId && (
                <Loading text="Loading variants" />
              )}
              {(() => {
                const roomVariants = variants[option?.roomTypeId] || null;

                if (!roomVariants) return;

                return roomVariants?.map((variant, i) => {
                  return (
                    <VariantPreviewSlab
                      variant={variant}
                      canSelect={accessToken && permissionLevel === 0}
                      key={i}
                      currency={option?.currency}
                      onClick={(id) => handleAddVariantToCart(id)}
                    />
                  );
                });
              })()}
            </CustomerSearchResultSlab>
          );
        })}
      </section>

      {selectionId && (
        <PopUpWindow
          wide
          onExit={handleCloseAddons}
          labelledBy="addon-title"
          describedBy="addon-text"
        >
          <AddonPicker
            items={selectionItems}
            addons={addons}
            currency={shoppingCart?.currency}
            addedIds={addedAddonIds}
            savingId={savingAddonId}
            errMsg={addonErr}
            onAdd={handleAddAddon}
            onDone={handleCloseAddons}
          />
        </PopUpWindow>
      )}
    </div>
  );
}
