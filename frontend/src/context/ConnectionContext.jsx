import { createContext, useContext, useState } from 'react';

const ConnectionContext = createContext({ status: 'OFFLINE', setStatus: () => {} });

export function ConnectionProvider({ children }) {
  const [status, setStatus] = useState('OFFLINE');
  return (
    <ConnectionContext.Provider value={{ status, setStatus }}>
      {children}
    </ConnectionContext.Provider>
  );
}

export function useConnectionStatus() {
  return useContext(ConnectionContext);
}
