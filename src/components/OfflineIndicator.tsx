import React from 'react';
import { WifiOff } from 'lucide-react';
import { useOnlineStatus } from '../usePWAInstall';

export const OfflineIndicator: React.FC = () => {
  const isOnline = useOnlineStatus();

  if (isOnline) return null;

  return (
    <div
      role="status"
      className="fixed bottom-20 lg:bottom-5 left-4 z-50 flex items-center gap-2 rounded-md bg-[#332923] border border-[#B66B50] px-3.5 py-2 text-xs font-medium text-[#FAF7F0] shadow-lg"
    >
      <WifiOff className="w-3.5 h-3.5 text-[#D9C8AF]" />
      <span>Offline Mode — Translator works locally</span>
    </div>
  );
};
