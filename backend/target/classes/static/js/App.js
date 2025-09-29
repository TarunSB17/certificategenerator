class App extends React.Component {
    constructor(props) {
        super(props);
        this.state = {
            certificates: [],
            loading: true,
            error: null
        };
    }

    componentDidMount() {
        this.fetchCertificates();
    }

    fetchCertificates = async () => {
        try {
            const response = await fetch('http://localhost:8080/api/certificates');
            if (!response.ok) {
                throw new Error('Failed to fetch certificates');
            }
            const data = await response.json();
            this.setState({ certificates: data, loading: false });
        } catch (error) {
            this.setState({ error: error.message, loading: false });
        }
    };

    render() {
        const { certificates, loading, error } = this.state;
        
        if (loading) {
            return <div>Loading...</div>;
        }

        if (error) {
            return <div>Error: {error}</div>;
        }

        return (
            <div className="container">
                <h1>Certificate Generator</h1>
                <div className="certificates-list">
                    {certificates.map(certificate => (
                        <div key={certificate.id} className="certificate-item">
                            <h3>{certificate.name}</h3>
                            <p>{certificate.description}</p>
                            <button onClick={() => this.handlePreview(certificate.id)}>
                                Preview
                            </button>
                            <button onClick={() => this.handleDownload(certificate.id)}>
                                Download
                            </button>
                        </div>
                    ))}
                </div>
            </div>
        );
    }

    handlePreview = (id) => {
        window.location.href = `/api/certificates/${id}/preview`;
    };

    handleDownload = (id) => {
        window.location.href = `/api/certificates/${id}/download`;
    };
}

ReactDOM.createRoot(document.getElementById('root')).render(<App />);
