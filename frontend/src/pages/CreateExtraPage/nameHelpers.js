export const capitalizeFirst = (text) =>
    text.charAt(0).toUpperCase() + text.slice(1);

export const nameExists = (name, existingNames) => {
    const search = name.trim().toLowerCase();
    return existingNames.some((existing) => existing.toLowerCase() === search);
}
