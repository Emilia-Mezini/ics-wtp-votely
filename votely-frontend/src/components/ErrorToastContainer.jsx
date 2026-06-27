import {useErrorContext} from "../context/ErrorContextProvider.jsx";

export default function ErrorToastContainer() {
    const {visible, errorMessage} = useErrorContext();
    if (visible) {
        return <div className="toast-container position-absolute bottom-0 end-0 mb-4 me-4">
            <div className="toast show" role="alert">
                <div className="toast-header bg-danger">
                    <strong className="me-auto text-white">Error</strong>
                    <button type="button" className="btn-close" data-bs-dismiss="toast"></button>
                </div>
                <div className="toast-body bg-danger bg-opacity-25">{errorMessage}</div>
            </div>
        </div>;
    } else return <></>;
}