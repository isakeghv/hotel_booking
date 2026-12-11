import { useEffect, useState } from "react";
import styles from "./CustomerSearchResults.module.css";
import { useSearchParams } from "react-router";
import api from "../../services/callService";
import LoadingPage from "../LoadingPage/LoadingPage";
import CustomerSearchResultSlab from "../../components/CustomerSearchResultSlab/CustomerSearchResultSlab";
import Loading from "../../components/Loading/Loading";
import VariantPreviewSlab from "../../components/VariantPreviewSlab/VariantPreviewSlab";

export default function CustomerSearchResults({}) {
  const [searchParams, setSearchParams] = useSearchParams();

  const rooms = searchParams.get("rooms");
  const guests = searchParams.get("guests");
  const from = searchParams.get("from");
  const to = searchParams.get("to");

  const [searchErr, setSearchErr] = useState(null);

  const [isLoading, setIsLoading] = useState(true);
  const [isLoadingVariants, setIsLoadingVariants] = useState(null);
  const [variants, setVariants] = useState({});
  const [options, setOptions] = useState([]);

  const getAvailability = async () => {
    const res = await api.inventory.customerSearchAvailability(
      guests,
      rooms,
      from,
      to,
    );

    setIsLoading(false);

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

  useEffect(() => {
    setSearchErr(null);
    setIsLoading(true);
    getAvailability();
    setVariants({});
  }, [searchParams]);

  if (isLoading) {
    return <LoadingPage text="Searching options" />;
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
                      key={i}
                      currency={option?.currency}
                      onClick={(e) => console.log(e)}
                    />
                  );
                });
              })()}
            </CustomerSearchResultSlab>
          );
        })}
      </section>
    </div>
  );
}
