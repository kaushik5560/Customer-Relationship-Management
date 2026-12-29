export function exportToCsv(filename, columns, rows) {
  if (!rows || rows.length === 0) return;

  const escapeCell = (value) => {
    const str = value === null || value === undefined ? '' : String(value);
    const escaped = str.replaceAll('"', '""');
    return `"${escaped}"`;
  };

  const headerLine = columns.map((col) => escapeCell(col.label)).join(',');
  const dataLines = rows.map((row) =>
    columns
      .map((col) => {
        const raw = typeof col.accessor === 'function' ? col.accessor(row) : row[col.accessor];
        return escapeCell(raw);
      })
      .join(',')
  );

  const csvContent = [headerLine, ...dataLines].join('\n');
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);

  const link = document.createElement('a');
  link.href = url;
  link.download = `${filename}.csv`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
