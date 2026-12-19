export const formatDate = (iso: string | null) =>
  iso ? new Date(`${iso}T00:00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '—';

export const formatDateTime = (iso: string) =>
  new Date(iso).toLocaleString(undefined, {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  });

export const formatMoney = (amount: number, currency = 'INR') =>
  new Intl.NumberFormat(undefined, { style: 'currency', currency }).format(amount);

export const today = () => new Date().toLocaleDateString('en-CA');

export const currentMonth = () => today().slice(0, 7);
