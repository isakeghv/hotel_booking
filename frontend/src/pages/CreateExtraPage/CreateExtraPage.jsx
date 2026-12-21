import { useEffect, useState } from "react";
import styles from "./CreateExtraPage.module.css";
import api from "../../services/callService";
import { useAuth } from "../../contexts/AuthContext";
import { defaultExtra } from "./fieldDefaults";
import { capitalizeFirst, nameExists } from "./nameHelpers";
import Input from "../../components/Input/Input";
import Form from "../../components/Form/Form";
import Select from "../../components/Select/Select";
import Checkbox from "../../components/Checkbox/Checkbox";
import InfoTip from "../../components/InfoTip/InfoTip";
import Button from "../../components/Button/Button";
import PopUpWindow from "../../components/PopUpWindow/PopUpWindow";
import LoadingPage from "../LoadingPage/LoadingPage";
import Alert from "../../components/Alert/Alert";
import BackButton from "../../components/BackButton/BackButton";
import { useNavigate } from "react-router";

export default function CreateExtraPage() {
  const { accessToken } = useAuth();
  const [newExtra, setNewExtra] = useState(defaultExtra);
  const [newCategory, setNewCategory] = useState("");
  const [extras, setExtras] = useState(null);
  const [categories, setCategories] = useState(null);
  const [err, setErr] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [loadingText, setLoadingText] = useState("Loading");
  const [successMsg, setSuccessMsg] = useState(null);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [similarExtras, setSimilarExtras] = useState([]);
  const [similarCategories, setSimilarCategories] = useState([]);
  const [focusExtra, setFocusExtra] = useState(false);
  const [focuscategories, setFocuscategories] = useState(false);
  const [displayedExtras, setDisplayedExtras] = useState([]);
  const [showCategoryPopUp, setShowCategoryPopUp] = useState(false);
  const [extraNameErr, setExtraNameErr] = useState(null);
  const [categoryNameErr, setCategoryNameErr] = useState(null);
  const navigate = useNavigate();

  const handleGetCategories = async () => {
    const res = await api.inventory.getExtraCategories(accessToken);

    if (!res.ok) {
      setErr(res);
    }

    setCategories(res.data?.categories);
  };

  const handleGetExtras = async () => {
    const res = await api.inventory.getAddonExtras(accessToken);

    if (!res.ok) {
      setErr(res);
    }

    let extras =
      res?.data?.extras?.flatMap((category) => category.extras ?? []) ?? [];
    extras = extras.map((extra) => extra.name);

    setExtras(extras);
  };

  const handleCreateCategory = async () => {
    const name = capitalizeFirst(newCategory.trim());
    const categoryNames = (categories ?? []).map((item) => item.category);

    if (nameExists(name, categoryNames)) {
      setCategoryNameErr(
        `The category "${name}" already exists. Choose a different name.`,
      );
      return;
    }

    setShowCategoryPopUp(false);
    setSuccessMsg(null);
    handleSetLoadingText(`Creating the category ${name}`);
    const res = await api.inventory.createExtraCategory(accessToken, {
      category: name,
    });

    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setNewCategory("");
    setCategoryNameErr(null);
    setFocuscategories(false);
    setSuccessMsg(
      `The category "${name}" was created. You can now choose it as the category.`,
    );
    setLoadingText("Loading categories");
    await handleGetCategories();
    setIsLoading(false);
  };

  const handleAddExtra = async () => {
    const name = capitalizeFirst(newExtra.name.trim());

    if (nameExists(name, extras ?? [])) {
      setExtraNameErr(`"${name}" already exists. Choose a different name.`);
      return;
    }

    setSuccessMsg(null);
    handleSetLoadingText(`Creating ${name}`);
    const price =
      !newExtra.addonPossible || newExtra.price === ""
        ? 0
        : Number(newExtra.price);
    const data = { ...newExtra, name, price };
    const res = await api.inventory.createExtra(accessToken, data);

    if (!res.ok) {
      setIsLoading(false);
      setErr(res);
      return;
    }

    setNewExtra(defaultExtra);
    setExtraNameErr(null);
    setFocusExtra(false);
    setSuccessMsg(`"${name}" was created.`);
    setLoadingText("Loading services and items");
    await handleGetExtras();
    setIsLoading(false);
  };

  const handleSetLoadingText = (text) => {
    setLoadingText(text);
    setIsLoading(true);
  };

  const handleLoadPage = async () => {
    setErr(null);
    handleSetLoadingText("Loading categories, services and items");
    await Promise.all([handleGetCategories(), handleGetExtras()]);
    setIsLoading(false);
  };

  useEffect(() => {
    handleLoadPage();
  }, []);

  const handleSubmitCategories = () => {};

  const compareWithExisting = (input) => {
    const search = input.trim().toLowerCase();

    const matches = search
      ? (extras ?? []).filter((extra) => extra.toLowerCase().includes(search))
      : (extras ?? []);

    setDisplayedExtras(matches);
  };

  const handleInputExtra = (val) => {
    setNewExtra((prev) => ({ ...prev, name: val }));
    setExtraNameErr(null);

    const showMenu = val?.length > 0;
    setFocusExtra(showMenu);
    if (showMenu) compareWithExisting(val);
  };

  const handleChangeExtra = (field, value) => {
    setNewExtra((prev) => ({ ...prev, [field]: value }));
  };

  const handleChangeAddonPossible = (checked) => {
    setNewExtra((prev) =>
      checked
        ? { ...prev, addonPossible: true }
        : { ...prev, addonPossible: false, price: "", isPriceFixed: false },
    );
  };

  const handleInputCategory = (val) => {
    setNewCategory(val);
    setCategoryNameErr(null);

    const search = val.trim().toLowerCase();
    const showMenu = search.length > 0;
    setFocuscategories(showMenu);
    if (!showMenu) return;

    const matches = (categories ?? [])
      .map((category) => category.category)
      .filter((category) => category.toLowerCase().includes(search));
    setSimilarCategories(matches);
  };

  const handleSelectCategory = (categoryId) => {
    handleChangeExtra("categoryId", categoryId || null);
  };

  if (isLoading) return <LoadingPage text={loadingText} />;

  return (
    <div className={styles.wrapper}>
      <div className={styles.wrapper__top}>
        <BackButton page="Services and items" onClick={()=>navigate("/staff/extras")}/>
      <h1 className={styles.headline}>
        Create new service or item
      </h1>
      </div>
      <div className={styles.container}>
        {successMsg && <Alert status="success">{successMsg}</Alert>}
        <Form onSubmit={handleAddExtra}>
          <div className={styles.form__columns}>
            <div
              className={styles.form__main}
              role="group"
              aria-labelledby="details-title"
            >
              <p id="details-title" className={styles.form__heading}>
                Details
              </p>
              <div className={styles.form__field}>
                <Input
                  id="extra-name"
                  label="Name of the new service or item"
                  placeholder="For example: Breakfast"
                  minLength={5}
                  maxLength={50}
                  required
                  autoComplete="off"
                  value={newExtra.name}
                  errMsg={extraNameErr}
                  onChange={handleInputExtra}
                  onBlur={() => setFocusExtra(false)}
                />
                {focusExtra && (
                  <div className={styles.form__options}>
                    <p className={styles.form__paragraph}>
                      Existing services and items with a similar name:
                    </p>
                    <ul className={styles.form__list}>
                      {displayedExtras.map((extra, i) => (
                        <li className={styles.form__item} key={i}>
                          {extra}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>

              <div className={styles.category}>
                <Select
                  id="extra-category"
                  label="Category"
                  placeholder="Choose a category"
                  value={newExtra.categoryId ?? ""}
                  onChange={handleSelectCategory}
                >
                  {(categories ?? []).map((category) => (
                    <option key={category.categoryId} value={category.categoryId}>
                      {category.category}
                    </option>
                  ))}
                </Select>
                <Button
                  secondary
                  type="button"
                  text="Create new category"
                  onClick={() => setShowCategoryPopUp(true)}
                />
              </div>
              <div className={styles.price}>
                <Input
                  id="extra-price"
                  type="number"
                  label="Price in USD"
                  inputMode="numeric"
                  disabled={!newExtra.addonPossible}
                  minValue={0}
                  maxValue={10000}
                  value={newExtra.price}
                  describedBy="extra-price-help"
                  onChange={(value) => handleChangeExtra("price", value)}
                >
                  <InfoTip
                    id="extra-price-help"
                    text={
                      newExtra.addonPossible
                        ? "What guests pay when they add it to a booking. Can be 0."
                        : "Disabled because guests cannot add it to a booking. The price is set to 0. Tick \"Guests can add it to a booking\" to set a price."
                    }
                    label="More about: Price in USD"
                  />
                </Input>
              </div>
            </div>

            <div
              className={styles.settings}
              role="group"
              aria-labelledby="offer-title"
            >
              <p id="offer-title" className={styles.form__heading}>
                How it is offered
              </p>
              <Checkbox
                id="extra-addon-possible"
                describedBy="extra-addon-possible-help"
                label="Guests can add it to a booking"
                checked={newExtra.addonPossible}
                onChange={handleChangeAddonPossible}
              >
                <InfoTip
                  id="extra-addon-possible-help"
                  text="Otherwise it can only be included in room types and variants"
                  label="More about: Guests can add it to a booking"
                />
              </Checkbox>
              <Checkbox
                id="extra-price-fixed"
                describedBy="extra-price-fixed-help"
                label="Charge the price once per stay"
                disabled={!newExtra.addonPossible}
                checked={newExtra.isPriceFixed}
                onChange={(checked) =>
                  handleChangeExtra("isPriceFixed", checked)
                }
              >
                <InfoTip
                  id="extra-price-fixed-help"
                  text={
                    newExtra.addonPossible
                      ? "Otherwise it is charged for every night."
                      : "Disabled because guests cannot add it to a booking. Tick \"Guests can add it to a booking\" to choose how the price is charged."
                  }
                  label="More about: Charge the price once per stay"
                />
              </Checkbox>
              <Checkbox
                id="extra-active"
                describedBy="extra-active-help"
                label="Active"
                checked={newExtra.isActive}
                onChange={(checked) => handleChangeExtra("isActive", checked)}
              >
                <InfoTip
                  id="extra-active-help"
                  text="Inactive services and items are not offered to guests"
                  label="More about: Active"
                />
              </Checkbox>
            </div>
          </div>
          <Button type="submit" text="Create" aria="Create item"/>
        </Form>
      </div>

      {showCategoryPopUp && (
        <PopUpWindow
          labelledBy="category-popup-title"
          onExit={() => setShowCategoryPopUp(false)}
        >
          <div className={styles.popup}>
            <h2 id="category-popup-title" className={styles.popup__title}>
              Create a new category
            </h2>
            <Form onSubmit={handleCreateCategory}>
              <div className={styles.form__field}>
                <Input
                  id="category-name"
                  label="Name of the new category"
                  placeholder="For example: Food and drink"
                  minLength={2}
                  maxLength={50}
                  autoComplete="off"
                  value={newCategory}
                  errMsg={categoryNameErr}
                  onChange={handleInputCategory}
                  onBlur={() => setFocuscategories(false)}
                />
                {focuscategories && (
                  <div className={styles.form__options}>
                    <p className={styles.form__paragraph}>
                      Existing categories with a similar name:
                    </p>
                    <ul className={styles.form__list}>
                      {similarCategories.map((category, i) => (
                        <li className={styles.form__item} key={i}>
                          {category}
                        </li>
                      ))}
                    </ul>
                  </div>
                )}
              </div>
              <div className={styles.popup__actions}>
                <Button text="Create category" />
              </div>
            </Form>
          </div>
        </PopUpWindow>
      )}
    </div>
  );
}
