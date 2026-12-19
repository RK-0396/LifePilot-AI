export const formatDate = (iso: string | null) =>
  iso ? new Date(`${iso}T00:00:00`).toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' }) : '—';

export const formatDateTime = (iso: string) =>
  new Date(iso).toLocaleString(undefined, {
    day: 'numeric',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
  });

// Shows the wall-clock time of an ISO timestamp with offset (the app timezone), not the browser's.
export const formatWallClock = (iso: string) => formatDateTime(iso.slice(0, 19));

export const formatMoney = (amount: number, currency = 'INR') =>
  new Intl.NumberFormat(undefined, { style: 'currency', currency }).format(amount);

export const today = () => new Date().toLocaleDateString('en-CA');

export const currentMonth = () => today().slice(0, 7);
