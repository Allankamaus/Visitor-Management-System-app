import React, { useState } from 'react';
import mainActivityKt from '../../android/app/src/main/java/com/executivevms/app/MainActivity.kt?raw';
import vmsModelsKt from '../../android/app/src/main/java/com/executivevms/app/model/VmsModels.kt?raw';
import vmsViewModelKt from '../../android/app/src/main/java/com/executivevms/app/data/VmsViewModel.kt?raw';
import themeKt from '../../android/app/src/main/java/com/executivevms/app/theme/Theme.kt?raw';
import qrCodeCanvasKt from '../../android/app/src/main/java/com/executivevms/app/ui/components/QrCodeCanvas.kt?raw';
import estatesKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/EstatesDirectoryScreen.kt?raw';
import authKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/PortalAuthScreen.kt?raw';
import visitorsKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/VisitorsAndRequestScreen.kt?raw';
import createPassKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/CreateAndPassScreens.kt?raw';
import pendingKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/PendingApprovalsScreen.kt?raw';
import gateVerifyKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/GateVerifyScreen.kt?raw';
import adminKt from '../../android/app/src/main/java/com/executivevms/app/ui/screens/AdminPrivacyScreen.kt?raw';
import appGradleKts from '../../android/app/build.gradle.kts?raw';

interface KotlinSourceModalProps {
  open: boolean;
  onClose: () => void;
  onCopySuccess: (msg: string) => void;
}

const KOTLIN_FILES = [
  { id: 'MainActivity.kt', path: 'android/app/src/main/java/com/executivevms/app/MainActivity.kt', code: mainActivityKt },
  { id: 'VmsViewModel.kt', path: 'android/app/src/main/java/com/executivevms/app/data/VmsViewModel.kt', code: vmsViewModelKt },
  { id: 'VmsModels.kt', path: 'android/app/src/main/java/com/executivevms/app/model/VmsModels.kt', code: vmsModelsKt },
  { id: 'Theme.kt', path: 'android/app/src/main/java/com/executivevms/app/theme/Theme.kt', code: themeKt },
  { id: 'QrCodeCanvas.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/components/QrCodeCanvas.kt', code: qrCodeCanvasKt },
  { id: 'EstatesDirectoryScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/EstatesDirectoryScreen.kt', code: estatesKt },
  { id: 'PortalAuthScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/PortalAuthScreen.kt', code: authKt },
  { id: 'VisitorsAndRequestScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/VisitorsAndRequestScreen.kt', code: visitorsKt },
  { id: 'CreateAndPassScreens.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/CreateAndPassScreens.kt', code: createPassKt },
  { id: 'PendingApprovalsScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/PendingApprovalsScreen.kt', code: pendingKt },
  { id: 'GateVerifyScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/GateVerifyScreen.kt', code: gateVerifyKt },
  { id: 'AdminPrivacyScreen.kt', path: 'android/app/src/main/java/com/executivevms/app/ui/screens/AdminPrivacyScreen.kt', code: adminKt },
  { id: 'app/build.gradle.kts', path: 'android/app/build.gradle.kts', code: appGradleKts },
];

export const KotlinSourceModal: React.FC<KotlinSourceModalProps> = ({ open, onClose, onCopySuccess }) => {
  const [selectedId, setSelectedId] = useState(KOTLIN_FILES[0].id);

  if (!open) return null;

  const activeFile = KOTLIN_FILES.find((f) => f.id === selectedId) || KOTLIN_FILES[0];

  const handleCopy = async () => {
    try {
      await navigator.clipboard?.writeText(activeFile.code);
      onCopySuccess(`Copied ${activeFile.id} to clipboard`);
    } catch {
      onCopySuccess(`Viewing ${activeFile.id}`);
    }
  };

  return (
    <div className="fixed inset-0 z-[70] flex items-center justify-center bg-black/60 backdrop-blur-sm p-3 sm:p-6">
      <div className="bg-surface-container-lowest w-full max-w-5xl h-[85vh] rounded-xl shadow-2xl flex flex-col overflow-hidden border border-outline-variant/40">
        <div className="bg-primary text-on-primary px-4 py-3 flex items-center justify-between gap-3 shrink-0">
          <div className="min-w-0">
            <div className="text-[11px] font-semibold uppercase tracking-wider text-tertiary-fixed">
              Android Jetpack Compose Project
            </div>
            <h2 className="text-[15px] font-semibold truncate">{activeFile.path}</h2>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <button
              type="button"
              onClick={handleCopy}
              className="px-3 py-1.5 rounded-lg bg-primary-container hover:bg-white/15 text-white text-[12px] font-semibold flex items-center gap-1.5 transition-colors cursor-pointer whitespace-nowrap"
            >
              <span className="material-symbols-outlined text-[16px]">content_copy</span>
              <span>Copy Kotlin</span>
            </button>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close Kotlin source viewer"
              className="w-9 h-9 rounded-lg flex items-center justify-center text-white hover:bg-white/10 transition-colors cursor-pointer"
            >
              <span className="material-symbols-outlined text-[20px]">close</span>
            </button>
          </div>
        </div>

        <div className="flex-1 flex flex-col md:flex-row min-h-0">
          <div className="md:w-64 bg-surface-container-low border-b md:border-b-0 md:border-r border-surface-container-high overflow-x-auto md:overflow-y-auto p-2 flex md:flex-col gap-1 shrink-0">
            {KOTLIN_FILES.map((file) => {
              const active = file.id === activeFile.id;
              return (
                <button
                  key={file.id}
                  type="button"
                  onClick={() => setSelectedId(file.id)}
                  className={`px-3 py-2 rounded-lg text-left text-[12px] font-medium transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                    active
                      ? 'bg-primary text-on-primary font-semibold'
                      : 'text-on-surface-variant hover:bg-surface-container'
                  }`}
                >
                  {file.id}
                </button>
              );
            })}
          </div>
          <div className="flex-1 bg-[#0d1117] text-[#e6edf3] overflow-auto p-4 font-mono text-[12px] leading-relaxed">
            <pre className="whitespace-pre">{activeFile.code}</pre>
          </div>
        </div>
      </div>
    </div>
  );
};
