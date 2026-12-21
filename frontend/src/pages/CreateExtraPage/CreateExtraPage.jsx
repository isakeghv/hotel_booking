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

export default function CreateExtraPage() {
  const { accessToken } = useAuth();
  const [newExtra, setNewExtra] = useState(defaultExtra);
  const [newCategory, setNewCategory] = useState("");
  const [extras, setExtras] = useState(null);
  const [categories, setCategories] = useState(null);
  const [err, setErr] = useState(null);
  const [isLoading, setIsLoading] = useState(false);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [similarExtras, setSimilarExtras] = useState([]);
  const [similarCategories, setSimilarCategories] = useState([]);
  const [focusExtra, setFocusExtra] = useState(false);
  const [focuscategories, setFocuscategories] = useState(false);
  const [displayedExtras, setDisplayedExtras] = useState([]);
  const [showCategoryPopUp, setShowCategoryPopUp] = useState(false);
  const [extraNameErr, setExtraNameErr] = useState(null);
  const [categoryNameErr, setCategoryNameErr] = useState(null);

  const handleGetCategories = async () => {
    const res = await api.inventory.getExtraCategories(accessToken);

    if (!res.ok) {
      setErr(res);
    }

    setCategories(res.data?.categories);
  };

  const handleGetExtras = async () => {
    const res = await api.inventory.getAddonExtras(accessToken);

    setIsLoading(false);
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
    setIsLoading(true);
    const res = await api.inventory.createExtraCategory(accessToken, {
      category: name,
    });

    setIsLoading(false);
    if (!res.ok) {
      setErr(res);
      return;
    }

    setNewCategory("");
    await handleGetCategories();
  };

  const handleAddExtra = async () => {
    const name = capitalizeFirst(newExtra.name.trim());

    if (nameExists(name, extras ?? [])) {
      setExtraNameErr(`"${name}" already exists. Choose a different name.`);
      return;
    }

    setIsLoading(true);
    const price = newExtra.price === "" ? 0 : Number(newExtra.price);
    const data = { ...newExtra, name, price };
    const res = await api.inventory.createExtra(accessToken, data);

    setIsLoading(false);
    if (!res.ok) {
      setErr(res);
    }

    await handleGetExtras();
  };

  const handleResetStates = () => {
    setIsLoading(true);
    setErr(null);
  };

  useEffect(() => {
    handleResetStates();
    handleGetCategories();
    handleGetExtras();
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
    console.log("Value: ", val)
    setNewExtra((prev) => ({ ...prev, name: val }));
    setExtraNameErr(null);

    const showMenu = val?.length > 0;
    setFocusExtra(showMenu);
    if (showMenu) compareWithExisting(val);
  };

  const handleChangeExtra = (field, value) => {
    setNewExtra((prev) => ({ ...prev, [field]: value }));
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

  return (
    <div className={styles.wrapper}>
      <div className={styles.container}>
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
                  required={newExtra.addonPossible}
                  minValue={0}
                  maxValue={10000}
                  value={newExtra.price}
                  onChange={(value) => handleChangeExtra("price", value)}
                />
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
                onChange={(checked) =>
                  handleChangeExtra("addonPossible", checked)
                }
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
                checked={newExtra.isPriceFixed}
                onChange={(checked) =>
                  handleChangeExtra("isPriceFixed", checked)
                }
              >
                <InfoTip
                  id="extra-price-fixed-help"
                  text="Otherwise it is charged for every night"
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
