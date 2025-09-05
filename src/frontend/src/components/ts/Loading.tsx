import { Modal } from 'react-bootstrap';

interface Props {
    isLoading: boolean;
}

function Loading(props: Props) {
    const { isLoading } = props;
  return (
    <Modal  show={isLoading} centered>
      <Modal.Body style={{ display: 'flex', justifyContent: 'center', gap: '2rem', alignItems: 'center'}}>
        <img src="https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca_w200.gif" />
        <h3>Loading</h3>
      </Modal.Body>
    </Modal>
  )
}

export default Loading