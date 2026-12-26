export function computeCommission(amount: number, brokeragePercent: number) {
  const safePercent = Math.min(Math.max(brokeragePercent, 0), 50);
  const commission = Math.round(amount * (safePercent / 100) * 100) / 100;
  const teacherNet = Math.round((amount - commission) * 100) / 100;
  return { commission, teacherNet, brokeragePercent: safePercent };
}
