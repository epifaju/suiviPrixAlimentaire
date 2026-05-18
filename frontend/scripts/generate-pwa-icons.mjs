import sharp from 'sharp';
import { mkdir } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = join(dirname(fileURLToPath(import.meta.url)), '..', 'public', 'icons');
await mkdir(root, { recursive: true });

const color = { r: 26, g: 82, b: 118 };

for (const size of [192, 512]) {
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">
    <rect width="${size}" height="${size}" fill="#1A5276"/>
    <text x="50%" y="54%" dominant-baseline="middle" text-anchor="middle" fill="white" font-family="sans-serif" font-size="${size * 0.22}" font-weight="bold">FPT</text>
  </svg>`;
  await sharp(Buffer.from(svg)).png().toFile(join(root, `icon-${size}.png`));
  await sharp(Buffer.from(svg)).png().toFile(join(root, `icon-${size}-maskable.png`));
}

console.log('PWA icons generated in public/icons/');
