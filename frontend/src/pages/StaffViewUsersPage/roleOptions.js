export const roleValues = {
    Customer: 0,
    Employee: 1,
    Manager: 2,
}

export const roleOptionsFor = (permissionLevel) =>
    Object.keys(roleValues).filter((role) => roleValues[role] < permissionLevel);
