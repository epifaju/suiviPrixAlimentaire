import { useEffect, useState } from 'react';

export function useServiceWorker() {
  const [ready, setReady] = useState(false);

  useEffect(() => {
    if (!('serviceWorker' in navigator)) return;
    void navigator.serviceWorker
      .register('/sw.js')
      .then(() => setReady(true))
      .catch(() => setReady(false));
  }, []);

  return ready;
}
