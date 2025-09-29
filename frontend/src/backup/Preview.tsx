import React, { useState, useEffect } from 'react';
import { Box, Container, Paper, Typography, Alert, IconButton, Button } from '@mui/material';
import { useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { Download, Print } from '@mui/icons-material';
import axios from 'axios';

const Preview: React.FC = () => {
  const navigate = useNavigate();
  const { token } = useAuth();
  const { id } = useParams();
  const [certificate, setCertificate] = useState<any>(null);
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

  useEffect(() => {
    if (!id) {
      navigate('/dashboard');
      return;
    }

    fetchCertificate();
  }, [id, navigate]);

  const fetchCertificate = async () => {
    try {
      const response = await axios.get(
        `${API_URL}/api/certificates/${id}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setCertificate(response.data);
    } catch (err) {
      setError('Failed to load certificate preview');
    } finally {
      setIsLoading(false);
    }
  };

  const handleDownload = async () => {
    if (!certificate) return;

    try {
      const response = await axios.get(
        `${API_URL}/api/certificates/${id}/pdf`,
        {
          headers: { Authorization: `Bearer ${token}` },
          responseType: 'blob',
        }
      );

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `certificate_${certificate.id}.pdf`);
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    } catch (err) {
      setError('Failed to download certificate');
    }
  };

  if (isLoading) {
    return (
      <Container component="main" maxWidth="md">
        <Box sx={{ mt: 8 }}>
          <Typography>Loading certificate preview...</Typography>
        </Box>
      </Container>
    );
  }

  if (error) {
    return (
      <Container component="main" maxWidth="md">
        <Box sx={{ mt: 8 }}>
          <Alert severity="error">{error}</Alert>
          <Button onClick={() => navigate('/dashboard')} sx={{ mt: 2 }}>
            Back to Dashboard
          </Button>
        </Box>
      </Container>
    );
  }

  if (!certificate) {
    return null;
  }

  return (
    <Container component="main" maxWidth="md">
      <Box sx={{ mt: 8 }}>
        <Paper elevation={3} sx={{ p: 4 }}>
          <Box sx={{ position: 'relative' }}>
            <Typography variant="h4" align="center" gutterBottom>
              Certificate of Completion
            </Typography>
            <Typography variant="h5" align="center" gutterBottom>
              This is to certify that
            </Typography>
            <Typography variant="h4" align="center" gutterBottom>
              {certificate.recipientName}
            </Typography>
            <Typography variant="h5" align="center" gutterBottom>
              has successfully completed the course
            </Typography>
            <Typography variant="h4" align="center" gutterBottom>
              {certificate.courseName}
            </Typography>
            <Typography variant="h6" align="center" gutterBottom>
              Issued on {new Date(certificate.issueDate).toLocaleDateString()}
            </Typography>
            <Typography variant="h6" align="center" gutterBottom>
              {certificate.author}
            </Typography>
            
            <Box sx={{ position: 'absolute', top: 20, right: 20 }}>
              <IconButton onClick={handleDownload} color="primary">
                <Download />
              </IconButton>
              <IconButton onClick={() => window.print()} color="primary">
                <Print />
              </IconButton>
            </Box>
          </Box>
        </Paper>
        <Box sx={{ mt: 3, textAlign: 'center' }}>
          <Button
            variant="contained"
            onClick={() => navigate('/dashboard')}
            sx={{ mr: 2 }}
          >
            Back to Dashboard
          </Button>
          <Button
            variant="outlined"
            onClick={handleDownload}
          >
            Download Certificate
          </Button>
        </Box>
      </Box>
    </Container>
  );
};

export default Preview;
