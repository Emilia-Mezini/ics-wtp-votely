export const PAGE_SIZE = 5;

export default function Pagination({page, totalPages, onPageChange}) {
    if (totalPages <= 1) return null;
    return <div className="d-flex justify-content-center align-items-center gap-2 mt-2 mb-4">
        <button className="btn btn-outline-secondary btn-sm" disabled={page === 0}
                onClick={() => onPageChange(page - 1)}>Previous</button>
        <span className="text-muted small">Page {page + 1} of {totalPages}</span>
        <button className="btn btn-outline-secondary btn-sm" disabled={page === totalPages - 1}
                onClick={() => onPageChange(page + 1)}>Next</button>
    </div>;
}