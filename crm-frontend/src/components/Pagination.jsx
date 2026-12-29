import { ChevronLeft, ChevronRight } from 'lucide-react';

export default function Pagination({ page, totalPages, totalElements, size, onPageChange }) {
  if (totalElements === 0) return null;

  const start = page * size + 1;
  const end = Math.min((page + 1) * size, totalElements);

  return (
    <div className="pagination-bar">
      <span className="pagination-info">
        Showing <strong>{start}</strong>–<strong>{end}</strong> of <strong>{totalElements}</strong>
      </span>
      <div className="pagination-actions">
        <button
          className="btn btn-secondary btn-sm"
          disabled={page <= 0}
          onClick={() => onPageChange(page - 1)}
        >
          <ChevronLeft size={16} /> Prev
        </button>
        <span className="pagination-page">
          Page {page + 1} of {Math.max(totalPages, 1)}
        </span>
        <button
          className="btn btn-secondary btn-sm"
          disabled={page + 1 >= totalPages}
          onClick={() => onPageChange(page + 1)}
        >
          Next <ChevronRight size={16} />
        </button>
      </div>
    </div>
  );
}
