import React, { useState, useEffect } from 'react';
import { Box, Container, Paper, Typography, Button, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, IconButton } from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { Visibility, Delete } from '@mui/icons-material';
import axios from 'axios';

const Dashboard: React.FC = () => {
  const navigate = useNavigate();
  const { token, user } = useAuth();
  const [certificates, setCertificates] = useState<any[]>([]);
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080';

  useEffect(() => {
    if (!token) {
      navigate('/');
      return;
    }

    fetchCertificates();
  }, [token, navigate]);

  const fetchCertificates = async () => {
    try {
      const response = await axios.get(
        `${API_URL}/api/certificates/user`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setCertificates(response.data);
    } catch (err) {
      setError('Failed to load certificates');
    } finally {
      setIsLoading(false);
    }
  };

  const handleView = (id: string) => {
    navigate(`/certificate/preview/${id}`);
  };

  const handleDelete = async (id: string) => {
    if (!window.confirm('Are you sure you want to delete this certificate?')) {
      return;
    }

    try {
      await axios.delete(
        `${API_URL}/api/certificates/${id}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setCertificates(prev => prev.filter(cert => cert.id !== id));
    } catch (err) {
      setError('Failed to delete certificate');
    }
  };

  if (isLoading) {
    return (
      <Container component="main" maxWidth="lg">
        <Box sx={{ mt: 8 }}>
          <Typography>Loading certificates...</Typography>
        </Box>
      </Container>
    );
  }

  return (
    <Container component="main" maxWidth="lg">
      <Box sx={{ mt: 8 }}>
        <Paper elevation={3} sx={{ p: 4 }}>
          <Typography variant="h4" gutterBottom>
            Welcome, {user?.username}!
          </Typography>
          <Button
            variant="contained"
            onClick={() => navigate('/certificate/new')}
            sx={{ mb: 3 }}
          >
            Create New Certificate
          </Button>
          
          <Typography variant="h6" gutterBottom>
            Your Certificates
          </Typography>
          
          <TableContainer>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>Recipient</TableCell>
                  <TableCell>Course</TableCell>
                  <TableCell>Issue Date</TableCell>
                  <TableCell>Actions</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {certificates.map((cert) => (
                  <TableRow key={cert.id}>
                    <TableCell>{cert.recipientName}</TableCell>
                    <TableCell>{cert.courseName}</TableCell>
                    <TableCell>{new Date(cert.issueDate).toLocaleDateString()}</TableCell>
                    <TableCell>
                      <IconButton onClick={() => handleView(cert.id)} color="primary">
                        <Visibility />
                      </IconButton>
                      <IconButton onClick={() => handleDelete(cert.id)} color="error">
                        <Delete />
                      </IconButton>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        </Paper>
      </Box>
    </Container>
  );
};

export default Dashboard;
