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
  const [extras, setExtras] = useState(null);
  const [addonItems, setAddonItems] = useState([]);
  const [addonStep, setAddonStep] = useState(0);
  const [addedAddons, setAddedAddons] = useState({});
  const [addonCapacity, setAddonCapacity] = useState(0);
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

  const handleAddVariantToCart = async (id, capacity) => {
    setIsLoading("Updating options")
    const data = {
      variantId: id,
      amount: Number(rooms),
      from: from,
      to: to,
    };

    const previousItemIds = new Set(
      shoppingCart?.items?.map((item) => item.itemId),
    );

    const res = await api.cart.addRoom(data, accessToken);


    if (!res.ok) {
      setSearchErr(res);
      setIsLoading(null)
      return;
    }

    const updatedCart = res.data.cart;
    setShoppingCart(updatedCart);

    const newItems =
      updatedCart?.items?.filter((item) => !previousItemIds.has(item.itemId)) ??
      [];

    if (newItems.length === 0) return;

    if (!extras) {
      const addonsRes = await api.inventory.getAddonExtras(accessToken);

      if (!addonsRes.ok) return;

      setIsLoading(null);

      setExtras(addonsRes.data?.extras);
    }

    setAddonErr(null);
    setAddedAddons({});
    setAddonStep(0);
    setAddonCapacity(capacity ?? 0);
    setAddonItems(newItems);
  };

  const handleCloseAddons = () => {
    setAddonItems([]);
    setAddedAddons({});
    setAddonStep(0);
    setAddonErr(null);
  };

  const handleNextAddonStep = () => {
    setAddonErr(null);

    if (addonStep + 1 >= addonItems.length) {
      handleCloseAddons();
      return;
    }

    setAddonStep((prev) => prev + 1);
  };

  const handleAddAddon = async (extraId, amount) => {
    if (savingAddonId) return;

    const item = addonItems[addonStep];
    setSavingAddonId(extraId);
    setAddonErr(null);

    const res = await api.cart.addExtra(accessToken, item.itemId, extraId, {
      amount,
    });

    setSavingAddonId(null);

    if (!res.ok) {
      setAddonErr("The add-on could not be added. Please try again.");
      return;
    }

    setShoppingCart(res.data.cart);
    setAddedAddons((prev) => ({
      ...prev,
      [item.itemId]: { ...prev[item.itemId], [extraId]: amount },
    }));
  };

  const currentAddonItem = addonItems[addonStep];

  const addonLimits = (extras ?? [])
    .flatMap((category) => category.extras ?? [])
    .reduce((limits, extra) => {
    const usedInOtherRooms = addonItems
      .filter((item) => item.itemId !== currentAddonItem?.itemId)
      .reduce(
        (sum, item) => sum + (addedAddons[item.itemId]?.[extra.extraId] ?? 0),
        0,
      );

    limits[extra.extraId] = Math.min(
      addonCapacity,
      Number(guests) - usedInOtherRooms,
      10,
    );
    return limits;
  }, {});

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
                      onClick={(id) =>
                        handleAddVariantToCart(id, option?.capacity)
                      }
                    />
                  );
                });
              })()}
            </CustomerSearchResultSlab>
          );
        })}
      </section>

      {currentAddonItem && (
        <PopUpWindow
          wide
          onExit={handleCloseAddons}
          labelledBy="addon-title"
          describedBy="addon-text"
        >
          <AddonPicker
            key={currentAddonItem.itemId}
            item={currentAddonItem}
            position={addonStep + 1}
            count={addonItems.length}
            extras={extras ?? []}
            currency={shoppingCart?.currency}
            limits={addonLimits}
            added={addedAddons[currentAddonItem.itemId] ?? {}}
            savingId={savingAddonId}
            errMsg={addonErr}
            onAdd={handleAddAddon}
            onNext={handleNextAddonStep}
          />
        </PopUpWindow>
      )}
    </div>
  );
}
