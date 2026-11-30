import React, { useMemo } from 'react';

interface QrCodeMatrixProps {
  value: string;
  className?: string;
}

/**
 * Deterministic 15x15 QR-style vector matrix seeded by the pass ID & PIN.
 * Preserves the crisp geometric finder corners and data module aesthetic.
 */
export const QrCodeMatrix: React.FC<QrCodeMatrixProps> = ({ value, className = 'w-48 h-48' }) => {
  const modules = useMemo(() => {
    const size = 15;
    let hash = 2166136261;
    for (let i = 0; i < value.length; i++) {
      hash ^= value.charCodeAt(i);
      hash = Math.imul(hash, 16777619);
    }

    const cells: Array<{ x: number; y: number }> = [];
    for (let row = 0; row < size; row++) {
      for (let col = 0; col < size; col++) {
        // Skip the 3 5x5 finder pattern zones (plus 1-cell quiet margin)
        const inTopLeft = row < 6 && col < 6;
        const inTopRight = row < 6 && col >= size - 6;
        const inBottomLeft = row >= size - 6 && col < 6;
        if (inTopLeft || inTopRight || inBottomLeft) continue;

        // Deterministic PRNG per cell
        hash ^= (row * 31 + col * 17 + 7) & 0xff;
        hash = Math.imul(hash, 16777619);
        if ((hash >>> 3) % 2 === 0 || (row === 6 && col % 2 === 0) || (col === 6 && row % 2 === 0)) {
          cells.push({ x: 10 + col * 9.33, y: 10 + row * 9.33 });
        }
      }
    }
    return cells;
  }, [value]);

  return (
    <svg
      className={`${className} text-primary`}
      fill="currentColor"
      viewBox="0 0 160 160"
      xmlns="http://www.w3.org/2000/svg"
      role="img"
      aria-label={`Gate Pass QR Code for ${value}`}
    >
      {/* Top Left Corner Marker */}
      <rect fill="currentColor" height="45" rx="3" width="45" x="10" y="10" />
      <rect fill="#ffffff" height="29" width="29" x="18" y="18" />
      <rect fill="currentColor" height="15" width="15" x="25" y="25" />

      {/* Top Right Corner Marker */}
      <rect fill="currentColor" height="45" rx="3" width="45" x="105" y="10" />
      <rect fill="#ffffff" height="29" width="29" x="113" y="18" />
      <rect fill="currentColor" height="15" width="15" x="120" y="25" />

      {/* Bottom Left Corner Marker */}
      <rect fill="currentColor" height="45" rx="3" width="45" x="10" y="105" />
      <rect fill="#ffffff" height="29" width="29" x="18" y="113" />
      <rect fill="currentColor" height="15" width="15" x="25" y="120" />

      {/* Deterministic Data Modules */}
      {modules.map((cell, idx) => (
        <rect
          key={idx}
          fill="currentColor"
          height="8"
          width="8"
          rx="0.8"
          x={cell.x.toFixed(1)}
          y={cell.y.toFixed(1)}
        />
      ))}
    </svg>
  );
};
