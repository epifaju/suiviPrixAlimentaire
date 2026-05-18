interface ChartSkeletonProps {
  height?: number;
  className?: string;
}

export function ChartSkeleton({ height = 288, className = '' }: ChartSkeletonProps) {
  return (
    <div
      className={`w-full animate-pulse rounded-xl bg-slate-200 ${className}`}
      style={{ height }}
      aria-hidden
    />
  );
}
