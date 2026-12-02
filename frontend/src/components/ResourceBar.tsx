export function ResourceBar({ percent }: { percent: number }) {
  const level = percent >= 95 ? 'danger' : percent >= 80 ? 'warn' : '';
  return (
    <div className="bar" title={`${percent}% used`}>
      <div className={level} style={{ width: `${Math.min(100, percent)}%` }} />
    </div>
  );
}
